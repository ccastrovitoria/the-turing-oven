package com.turingoven.Adaptadores.Apresentacao.Presenters;

import java.util.List;

/* UC6: NEW — Organiza o resultado da submissão do pedido para a resposta da API, com o número, o status, 
os valores calculados e, se o pedido for negado, a descrição dos itens sem estoque */

public record PedidoPresenter(
    boolean aprovado,
    long numero,
    String status,
    String enderecoEntrega,
    double valor,
    double desconto,
    double impostos,
    double valorCobrado,
    List<String> itensIndisponiveis
) {}