package com.turingoven.Aplicacao.Requests;

import java.util.List;

/* UC6: NEW — Transporta os dados que o cliente envia para submeter um pedido: endereço de entrega 
e a lista de itens com o produto e a quantidade de cada um

UC12: O CPF saiu do corpo da requisição, agora ele vem do cliente que entrou no sistema (pelo token)
SubmeterPedidoRequest(String cpfCliente, String enderecoEntrega, ...) → substituido → SubmeterPedidoRequest(String enderecoEntrega, ...) */

public record SubmeterPedidoRequest(String enderecoEntrega, List<ItemRequest> itens) {

    // Um item do pedido como o cliente envia: o ID do produto e quantas unidades deseja
    public record ItemRequest(long idProduto, int quantidade) {}
}