
package com.turingoven.Dominio.Servicos;

import com.turingoven.Dominio.Entidades.Pedido;

//interface aplicando Strategy
public interface PoliticaDesconto {

    String codigo();

    String descricao();

    int calcularDesconto(Pedido pedido, int quantidadePedidosUltimos20Dias);

}
