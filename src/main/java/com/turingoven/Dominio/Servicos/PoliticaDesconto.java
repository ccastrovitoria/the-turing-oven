package com.turingoven.Dominio.Servicos;

import com.turingoven.Dominio.Entidades.Pedido;

/* UC3: NEW — Toda classe que implementar PoliticaDesconto precisa informar o seu código, a sua descrição e
como calcula o desconto, permitindo trocar a política sem alterar o resto do sistema */

public interface PoliticaDesconto {

    // Código usado para escolher a política (ex. "Fidelidade")
    String codigo();

    // Texto que explica a política para o administrador
    String descricao();

    // Calcula o desconto do pedido (valores em centavos)
    int calcularDesconto(Pedido pedido, int quantidadePedidosUltimos20Dias);
}
