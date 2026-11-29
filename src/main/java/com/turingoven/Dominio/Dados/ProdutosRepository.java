package com.turingoven.Dominio.Dados;

import java.util.List;

import com.turingoven.Dominio.Entidades.Produto;

public interface ProdutosRepository {
    Produto recuperaProdutoPorid(long id);
    List<Produto> recuperaProdutosCardapio(long id);

    /* UC6: Toda classe que implementar ProdutosRepository precisa oferecer uma operação chamada 
    marcaIndisponivel, que recebe o ID de um produto e o marca como indisponível quando faltam 
    ingredientes no estoque para prepará-lo */

    void marcaIndisponivel(long id);
}
