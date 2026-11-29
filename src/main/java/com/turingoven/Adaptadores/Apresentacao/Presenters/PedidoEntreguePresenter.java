package com.turingoven.Adaptadores.Apresentacao.Presenters;

import java.time.LocalDateTime;

// UC10: NEW — Organiza os dados de cada pedido entregue para a resposta da API
public record PedidoEntreguePresenter(
    long numero,
    String enderecoEntrega,
    LocalDateTime dataHoraPedido,
    LocalDateTime dataHoraPagamento,
    double valorCobrado
) {}