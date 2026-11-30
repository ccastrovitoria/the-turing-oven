package com.turingoven.Aplicacao;

import org.springframework.stereotype.Component;

import com.turingoven.Aplicacao.Responses.PoliticasDescontoResponse;
import com.turingoven.Dominio.Servicos.PoliticasDescontoService;

/* UC3: NEW — Caso de uso Listar as políticas de desconto, pede ao PoliticasDescontoService as políticas
disponíveis e devolve em um PoliticasDescontoResponse */

@Component // Anotação para indicar que esta classe é um componente gerenciado pelo Spring
public class RecuperaListaPoliticasDescontoUC {

    private final PoliticasDescontoService politicasDescontoService;

    public RecuperaListaPoliticasDescontoUC(
            PoliticasDescontoService politicasDescontoService) {
        this.politicasDescontoService = politicasDescontoService;
    }

    // Executa a UC3: devolve a lista de políticas disponíveis
    public PoliticasDescontoResponse run() {
        return new PoliticasDescontoResponse(
            politicasDescontoService.listarPoliticasDisponiveis()
        );
    }
}
