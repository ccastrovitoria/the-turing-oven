package com.turingoven.Dominio.Dados;

import java.util.List;

import com.turingoven.Dominio.Entidades.Produto;

public interface ProdutosRepository {
    Produto recuperaProdutoPorid(long id);
    List<Produto> recuperaProdutosCardapio(long id);

    /* UC6: NEW — Verifica se o estoque tem ingredientes suficientes para os itens de um pedido, desconta as porções 
    usadas quando o pedido é aprovado (cada ingrediente da receita gasta 1 porção por unidade) e, quando o estoque é 
    reposto ou um pedido é cancelado, reabilita os produtos que voltaram a ter ingredientes */

    void marcaIndisponivel(long id);

    // Marca o produto como disponível de novo quando o estoque é reposto
    void marcaDisponivel(long id);

    // Retorna os produtos que estão marcados como indisponíveis
    List<Produto> recuperaIndisponiveis();
}
