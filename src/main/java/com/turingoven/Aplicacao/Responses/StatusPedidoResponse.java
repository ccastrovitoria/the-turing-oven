package com.turingoven.Aplicacao.Responses;

import com.turingoven.Dominio.Entidades.Pedido;

// UC7: NEW — Transporta o número e o status atual do pedido consultado para o Controller
public record StatusPedidoResponse(long numero, Pedido.Status status) {
}