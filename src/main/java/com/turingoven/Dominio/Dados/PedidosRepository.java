package com.turingoven.Dominio.Dados;

import com.turingoven.Dominio.Entidades.Pedido;

/* UC6: NEW — Toda classe que implementar PedidosRepository precisa oferecer as operações abaixo, 
usadas para guardar e consultar os pedidos */

public interface PedidosRepository {

    // Guarda um pedido aprovado no banco e retorna o pedido com o número gerado
    Pedido salva(Pedido pedido);

    // UC7: Busca um pedido salvo pelo número, com cliente e itens, e retorna null se ele não existir
    Pedido recuperaPorId(long id);

    // UC8: Altera no banco o status do pedido informado
    void atualizaStatus(long id, Pedido.Status status);
}