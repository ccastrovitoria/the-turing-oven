
package com.turingoven.Adaptadores.Apresentacao;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.turingoven.Adaptadores.Apresentacao.Presenters.PoliticaDescontoPresenter;
import com.turingoven.Aplicacao.DefinirPoliticaDescontoCorrenteUC;
import com.turingoven.Aplicacao.RecuperaListaPoliticasDescontoUC;
import com.turingoven.Aplicacao.Requests.DefinirPoliticaDescontoRequest;
import com.turingoven.Dominio.Servicos.PoliticaDesconto;
import com.turingoven.Dominio.Servicos.PoliticasDescontoService;

@RestController
@RequestMapping("/politicas-desconto")
public class PoliticasDescontoController {

    private final RecuperaListaPoliticasDescontoUC recuperaListaPoliticasDescontoUC;
    private final DefinirPoliticaDescontoCorrenteUC definirPoliticaDescontoCorrenteUC;
    private final PoliticasDescontoService politicasDescontoService;

    public PoliticasDescontoController(
        RecuperaListaPoliticasDescontoUC recuperaListaPoliticasDescontoUC,
        DefinirPoliticaDescontoCorrenteUC definirPoliticaDescontoCorrenteUC,
        PoliticasDescontoService politicasDescontoService
    ) {
        this.recuperaListaPoliticasDescontoUC = recuperaListaPoliticasDescontoUC;
        this.definirPoliticaDescontoCorrenteUC = definirPoliticaDescontoCorrenteUC;
        this.politicasDescontoService = politicasDescontoService;
    }

    // UC3: retorna a lista de políticas de desconto disponíveis.
    @GetMapping("/lista")
    @CrossOrigin("*")
    public List<PoliticaDescontoPresenter> recuperaListaPoliticasDesconto() {

        return recuperaListaPoliticasDescontoUC.run().politicas().stream()
            .map(politica -> new PoliticaDescontoPresenter(
                politica.codigo(),
                politica.descricao()
            ))
            .toList();
    }

    // UC4: define a política de desconto corrente.
    @PutMapping("/corrente")
    @CrossOrigin("*")
    public PoliticaDescontoPresenter definirPoliticaCorrente(
        @RequestBody DefinirPoliticaDescontoRequest request
    ) {

        try {
            // Executa o caso de uso e recebe a política selecionada.
            PoliticaDesconto politica =
                definirPoliticaDescontoCorrenteUC.run(request);

            // Converte o objeto de domínio para o Presenter da API.
            return new PoliticaDescontoPresenter(
                politica.codigo(),
                politica.descricao()
            );

        } catch (IllegalArgumentException exception) {

            // Código inexistente: responde com HTTP 400 (Bad Request).
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
            );
        }
    }

    // Permite consultar qual política está selecionada atualmente.
    @GetMapping("/corrente")
    @CrossOrigin("*")
    public PoliticaDescontoPresenter obterPoliticaCorrente() {

        PoliticaDesconto politica =
            politicasDescontoService.obterPoliticaCorrente();

        return new PoliticaDescontoPresenter(
            politica.codigo(),
            politica.descricao()
        );
    }
}
