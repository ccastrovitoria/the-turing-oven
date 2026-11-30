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
import com.turingoven.Aplicacao.DefinirPoliticaDescontoAtualUC;
import com.turingoven.Aplicacao.RecuperaListaPoliticasDescontoUC;
import com.turingoven.Aplicacao.RecuperarPoliticaDescontoAtualUC;
import com.turingoven.Aplicacao.Requests.DefinirPoliticaDescontoRequest;
import com.turingoven.Dominio.Servicos.PoliticaDesconto;

@RestController
@RequestMapping("/politicas-desconto")
public class PoliticasDescontoController {

    private final RecuperaListaPoliticasDescontoUC recuperaListaPoliticasDescontoUC;
    private final DefinirPoliticaDescontoAtualUC definirPoliticaDescontoAtualUC;
    private final RecuperarPoliticaDescontoAtualUC recuperarPoliticaDescontoAtualUC;

    public PoliticasDescontoController(
        RecuperaListaPoliticasDescontoUC recuperaListaPoliticasDescontoUC,
        DefinirPoliticaDescontoAtualUC definirPoliticaDescontoAtualUC,
        RecuperarPoliticaDescontoAtualUC recuperarPoliticaDescontoAtualUC
    ) {
        this.recuperaListaPoliticasDescontoUC = recuperaListaPoliticasDescontoUC;
        this.definirPoliticaDescontoAtualUC = definirPoliticaDescontoAtualUC;
        this.recuperarPoliticaDescontoAtualUC = recuperarPoliticaDescontoAtualUC;
    }

    // UC3: retorna a lista de políticas de desconto disponíveis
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

    // UC4: define a política de desconto atual
    @PutMapping("/atual")
    @CrossOrigin("*")
    public PoliticaDescontoPresenter definirPoliticaAtual(
        @RequestBody DefinirPoliticaDescontoRequest request
    ) {

        try {
            PoliticaDesconto politica =
                definirPoliticaDescontoAtualUC.run(request);

            return new PoliticaDescontoPresenter(
                politica.codigo(),
                politica.descricao()
            );

        } catch (IllegalArgumentException exception) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
            );
        }
    }

    // UC4: recupera a política de desconto atual
    @GetMapping("/atual")
    @CrossOrigin("*")
    public PoliticaDescontoPresenter obterPoliticaAtual() {

        PoliticaDesconto politica =
            recuperarPoliticaDescontoAtualUC.run();

        return new PoliticaDescontoPresenter(
            politica.codigo(),
            politica.descricao()
        );
    }
}
