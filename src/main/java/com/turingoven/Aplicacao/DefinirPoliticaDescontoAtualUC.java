package com.turingoven.Aplicacao;

import org.springframework.stereotype.Component;

import com.turingoven.Aplicacao.Requests.DefinirPoliticaDescontoRequest;
import com.turingoven.Dominio.Servicos.PoliticaDesconto;
import com.turingoven.Dominio.Servicos.PoliticasDescontoService;

// UC4: CLASSE NOVA — Define a política de desconto atual
@Component
public class DefinirPoliticaDescontoAtualUC {

    private final PoliticasDescontoService politicasDescontoService;

    public DefinirPoliticaDescontoAtualUC(
        PoliticasDescontoService politicasDescontoService
    ) {
        this.politicasDescontoService = politicasDescontoService;
    }

    // Executa o caso de uso e define a política de desconto atual
    public PoliticaDesconto run(DefinirPoliticaDescontoRequest request) {
        return politicasDescontoService.definirPoliticaAtual(request.codigo());
    }
}
