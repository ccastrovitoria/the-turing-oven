package com.turingoven.Dominio.Dados;

import com.turingoven.Dominio.Entidades.ItemEstoque;

/* UC6: NEW — Toda classe que implementar EstoqueRepository precisa oferecer as operações abaixo, 
usadas para verificar se existem ingredientes suficientes para atender um pedido */

public interface EstoqueRepository {

    // Retorna o item de estoque de um ingrediente, com a quantidade de porções disponíveis
    ItemEstoque recuperaPorIngrediente(long idIngrediente);

    // Altera a quantidade de porções de um ingrediente no estoque
    void atualizaQuantidade(long idIngrediente, int quantidade);
}