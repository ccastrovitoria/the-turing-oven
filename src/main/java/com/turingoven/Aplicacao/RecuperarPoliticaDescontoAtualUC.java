package com.turingoven.Aplicacao;

import org.springframework.stereotype.Component;

import com.turingoven.Dominio.Servicos.PoliticaDesconto;
import com.turingoven.Dominio.Servicos.PoliticasDescontoService;

// UC4: CLASSE NOVA — Recupera a política de desconto atual
@Component
public class RecuperarPoliticaDescontoAtualUC {

    private final PoliticasDescontoService politicasDescontoService;

    public RecuperarPoliticaDescontoAtualUC(
        PoliticasDescontoService politicasDescontoService
    ) {
        this.politicasDescontoService = politicasDescontoService;
    }

    // Executa o caso de uso e recupera a política de desconto atual
    public PoliticaDesconto run() {
        return politicasDescontoService.obterPoliticaAtual();
    }
}
