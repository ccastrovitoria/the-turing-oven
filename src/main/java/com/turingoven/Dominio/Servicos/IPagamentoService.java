package com.turingoven.Dominio.Servicos;

import com.turingoven.Dominio.Entidades.Pedido;

/* UC9: NEW — Toda classe que implementar IPagamentoService precisa efetuar o pagamento de um pedido, 
permitindo trocar o pagamento simulado por um meio de pagamento real no futuro */

public interface IPagamentoService {

    // Efetua o pagamento do pedido e retorna se ele foi aprovado
    boolean efetuaPagamento(Pedido pedido);
}