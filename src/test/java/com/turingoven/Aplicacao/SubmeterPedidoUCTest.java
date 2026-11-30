package com.turingoven.Aplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.turingoven.Aplicacao.Requests.SubmeterPedidoRequest;
import com.turingoven.Aplicacao.Responses.SubmeterPedidoResponse;
import com.turingoven.Dominio.Entidades.Pedido;
import com.turingoven.Dominio.Entidades.Produto;
import com.turingoven.Dominio.Entidades.Receita;
import com.turingoven.Dominio.Servicos.PedidoService;

/* UC6: NEW — Testes unitários do SubmeterPedidoUC, trocando o PedidoService por um dublê (mock do Mockito) 
que devolve o que cada teste definir, assim só o caso de uso é testado, sem Spring nem banco de dados

Casos de teste:
CT1 — O mesmo produto enviado duas vezes (1 + 2) → o caso de uso soma e pede ao PedidoService 3 unidades
CT2 — O PedidoService não devolve itens sem estoque → a resposta vem como aprovada
CT3 — O PedidoService devolve um produto sem estoque → a resposta vem como negada, com esse produto
CT4 — Pedido enviado sem lista de itens → o caso de uso pede ao PedidoService com a lista vazia (quem recusa é o serviço) */

class SubmeterPedidoUCTest {
    private static final String CPF = "9001";

    // Pedido de exemplo que o dublê devolve quando o caso de uso pede para criar o pedido
    private Pedido pedidoExemplo() {
        return new Pedido(0, null, "Rua das Flores, 100", LocalDateTime.now(), null, List.of(),
            Pedido.Status.NOVO, 0, 0, 0, 0);
    }

    // Produto de exemplo, usado como item sem estoque no CT3
    private Produto produtoExemplo() {
        return new Produto(1, "Pizza calabresa", new Receita(1, "Pizza calabresa", List.of()), 5500);
    }

    @Test // CT1
    void somaQuantidadesDoMesmoProduto() {
        PedidoService servico = mock(PedidoService.class);
        SubmeterPedidoUC casoDeUso = new SubmeterPedidoUC(servico);
        when(servico.criaPedido(any(), any(), anyMap())).thenReturn(pedidoExemplo());
        when(servico.aprovaPedido(any())).thenReturn(List.of());

        SubmeterPedidoRequest request = new SubmeterPedidoRequest("", List.of(
            new SubmeterPedidoRequest.ItemRequest(1, 1),
            new SubmeterPedidoRequest.ItemRequest(1, 2)
        ));
        casoDeUso.run(CPF, request);

        verify(servico).criaPedido(eq(CPF), eq(""), eq(Map.of(1L, 3))); // Confere que chegou produto 1 → 3 unidades
    }

    @Test // CT2
    void semItensIndisponiveisPedidoAprovado() {
        PedidoService servico = mock(PedidoService.class);
        SubmeterPedidoUC casoDeUso = new SubmeterPedidoUC(servico);
        when(servico.criaPedido(any(), any(), anyMap())).thenReturn(pedidoExemplo());
        when(servico.aprovaPedido(any())).thenReturn(List.of()); // Lista vazia: tudo tem estoque

        SubmeterPedidoResponse resposta = casoDeUso.run(CPF,
            new SubmeterPedidoRequest("", List.of(new SubmeterPedidoRequest.ItemRequest(1, 1))));

        assertTrue(resposta.isAprovado());
    }

    @Test // CT3
    void comItemIndisponivelPedidoNegado() {
        PedidoService servico = mock(PedidoService.class);
        SubmeterPedidoUC casoDeUso = new SubmeterPedidoUC(servico);
        when(servico.criaPedido(any(), any(), anyMap())).thenReturn(pedidoExemplo());
        when(servico.aprovaPedido(any())).thenReturn(List.of(produtoExemplo())); // A calabresa ficou sem estoque

        SubmeterPedidoResponse resposta = casoDeUso.run(CPF,
            new SubmeterPedidoRequest("", List.of(new SubmeterPedidoRequest.ItemRequest(1, 40))));

        assertFalse(resposta.isAprovado());
        assertEquals("Pizza calabresa", resposta.getItensIndisponiveis().getFirst().getDescricao());
    }

    @Test // CT4
    void semListaDeItensEnviaMapaVazio() {
        PedidoService servico = mock(PedidoService.class);
        SubmeterPedidoUC casoDeUso = new SubmeterPedidoUC(servico);
        when(servico.criaPedido(any(), any(), anyMap())).thenReturn(pedidoExemplo());
        when(servico.aprovaPedido(any())).thenReturn(List.of());

        casoDeUso.run(CPF, new SubmeterPedidoRequest("", null));

        verify(servico).criaPedido(eq(CPF), eq(""), eq(Map.of())); // O mapa vai vazio e o PedidoService decide o erro
    }
}