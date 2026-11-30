
package com.turingoven.Aplicacao;

import org.springframework.stereotype.Component;

import com.turingoven.Aplicacao.Requests.DefinirPoliticaDescontoRequest;
import com.turingoven.Dominio.Servicos.PoliticaDesconto;
import com.turingoven.Dominio.Servicos.PoliticasDescontoService;

@Component
public class DefinirPoliticaDescontoCorrenteUC {

    // Serviço de domínio responsável pelas políticas de desconto.
    private final PoliticasDescontoService politicasDescontoService;

    // O Spring injeta o serviço necessário para executar o caso de uso.
    public DefinirPoliticaDescontoCorrenteUC(
        PoliticasDescontoService politicasDescontoService
    ) {
        this.politicasDescontoService = politicasDescontoService;
    }

    // Executa o caso de uso: define a política de desconto corrente.
    public PoliticaDesconto run(DefinirPoliticaDescontoRequest request) {

        // Delega ao serviço a validação do código e a atualização
        // da política corrente.
        return politicasDescontoService.definirPoliticaCorrente(
            request.codigo()
        );
    }
}
