package com.turingoven.Adaptadores.Dados;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/* JPA: NEW — Interface que o Spring implementa sozinho para ler e gravar a tabela produtos, com uma consulta 
gerada pelo nome do método e outra escrita à mão */

public interface ProdutoJPA_ItfRep extends JpaRepository<ProdutoJPA, Long> {

    // findBy + Disponivel + False → SELECT ... WHERE disponivel = false
    List<ProdutoJPA> findByDisponivelFalse();

    /* Produtos de um cardápio, passando pela tabela cardapio_produto, escrita à mão com @Query porque a 
    classe do cardápio só é migrada no próximo passo */

    @Query(
        value = "SELECT p.* FROM produtos p JOIN cardapio_produto cp ON p.id = cp.produto_id WHERE cp.cardapio_id = :idCardapio",
        nativeQuery = true // SQL escrito direto para o banco, como no JDBC
    )
    List<ProdutoJPA> buscaPorCardapio(@Param("idCardapio") long idCardapio); // @Param liga o valor ao :idCardapio
}