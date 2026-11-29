package com.turingoven.Aplicacao.Responses;

import java.util.List;

import com.turingoven.Dominio.Entidades.Pedido;

// UC10: NEW — Transporta a lista de pedidos entregues no período para o Controller
public record PedidosEntreguesResponse(List<Pedido> pedidos) {
}