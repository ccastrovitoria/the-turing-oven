package com.turingoven.Dominio.Servicos;

import com.turingoven.Dominio.Entidades.Pedido;

/* UC9: NEW — Toda classe que implementar IEntregaService precisa receber os pedidos prontos da cozinha, 
permitindo trocar a entrega simulada por uma real no futuro */

public interface IEntregaService {

    // Recebe um pedido pronto para ser entregue
    void chegadaDePedido(Pedido pedido);
}