package com.turingoven.Aplicacao.Responses;

import java.util.List;

import com.turingoven.Dominio.Entidades.Pedido;
import com.turingoven.Dominio.Entidades.Produto;

/* UC6: NEW — Transporta o resultado da submissão do pedido para o Controller: o pedido e a lista de 
produtos que não puderam ser atendidos por falta de ingredientes (vazia quando o pedido foi aprovado) */

public class SubmeterPedidoResponse {
    private Pedido pedido;
    private List<Produto> itensIndisponiveis;

    public SubmeterPedidoResponse(Pedido pedido, List<Produto> itensIndisponiveis) {
        this.pedido = pedido;
        this.itensIndisponiveis = itensIndisponiveis;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public List<Produto> getItensIndisponiveis() {
        return itensIndisponiveis;
    }

    // O pedido foi aprovado quando nenhum item ficou sem estoque
    public boolean isAprovado() {
        return itensIndisponiveis.isEmpty();
    }
}