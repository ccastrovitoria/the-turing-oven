package com.turingoven.Adaptadores.Dados;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import com.turingoven.Dominio.Entidades.Produto;

/* JPA: NEW — Representa uma linha da tabela produtos junto com a sua receita, que o JPA busca sozinho pela 
tabela de relacionamento produto_receita */

@Entity // Indica ao JPA que esta classe corresponde a uma tabela do banco
@Table(name = "produtos")
public class ProdutoJPA {
    @Id
    private long id;
    private String descricao;
    private int preco; // Preço em centavos
    private boolean disponivel;

    @ManyToOne(fetch = FetchType.EAGER) // Cada produto tem uma receita, e ela é carregada junto
    @JoinTable(
        name = "produto_receita", // Tabela que liga produto e receita
        joinColumns = @JoinColumn(name = "produto_id"), // Coluna que aponta para este produto
        inverseJoinColumns = @JoinColumn(name = "receita_id") // Coluna que aponta para a receita
    )
    private ReceitaJPA receita;

    protected ProdutoJPA() {} // O JPA precisa de um construtor vazio para criar o objeto ao ler do banco

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    // Converte para a entidade do domínio, junto com a receita e os ingredientes
    public Produto paraDominio() {
        return new Produto(id, descricao, receita.paraDominio(), preco);
    }
}