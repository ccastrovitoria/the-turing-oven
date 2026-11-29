package com.turingoven.Dominio.Dados;

import com.turingoven.Dominio.Entidades.Pedido;

/* UC6: NEW — Toda classe que implementar PedidosRepository precisa oferecer as operações abaixo, 
usadas para guardar e consultar os pedidos */

public interface PedidosRepository {

    // Guarda um pedido aprovado no banco e retorna o pedido com o número gerado
    Pedido salva(Pedido pedido);
}