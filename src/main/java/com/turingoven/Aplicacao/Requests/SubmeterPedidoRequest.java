package com.turingoven.Aplicacao.Requests;

import java.util.List;

/* UC6: NEW — Transporta os dados que o cliente envia para submeter um pedido: CPF, endereço de entrega 
e a lista de itens com o produto e a quantidade de cada um */

public record SubmeterPedidoRequest(String cpfCliente, String enderecoEntrega, List<ItemRequest> itens) {

    // Um item do pedido como o cliente envia: o ID do produto e quantas unidades deseja
    public record ItemRequest(long idProduto, int quantidade) {}
}