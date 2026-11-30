package com.turingoven.Dominio.Dados;

import java.util.List;

import com.turingoven.Dominio.Entidades.Produto;

public interface ProdutosRepository {
    Produto recuperaProdutoPorid(long id);
    List<Produto> recuperaProdutosCardapio(long id);

    /* UC6: Adicionados marcaIndisponivel, marcaDisponivel e recuperaIndisponiveis, usados pelo EstoqueService 
    para marcar os produtos sem ingredientes e reabilitá-los quando o estoque é reposto */

    // Marca o produto como indisponível quando faltam ingredientes no estoque
    void marcaIndisponivel(long id);

    // Marca o produto como disponível de novo quando o estoque é reposto
    void marcaDisponivel(long id);

    // Retorna os produtos que estão marcados como indisponíveis
    List<Produto> recuperaIndisponiveis();
}