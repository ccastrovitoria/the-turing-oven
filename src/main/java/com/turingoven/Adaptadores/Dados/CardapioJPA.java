package com.turingoven.Adaptadores.Dados;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import com.turingoven.Dominio.Entidades.CabecalhoCardapio;
import com.turingoven.Dominio.Entidades.Cardapio;

/* JPA: NEW — Representa uma linha da tabela cardapios junto com seus produtos, que o JPA busca sozinho pela 
tabela de relacionamento cardapio_produto */

@Entity // Indica ao JPA que esta classe corresponde a uma tabela do banco
@Table(name = "cardapios")
public class CardapioJPA {
    @Id
    private long id;
    private String titulo;
    private boolean atual; // UC2: indica qual é o cardápio atual

    @ManyToMany(fetch = FetchType.EAGER) // Um cardápio tem vários produtos e um produto está em vários cardápios
    @JoinTable(
        name = "cardapio_produto", // Tabela que liga as duas
        joinColumns = @JoinColumn(name = "cardapio_id"), // Coluna que aponta para este cardápio
        inverseJoinColumns = @JoinColumn(name = "produto_id") // Coluna que aponta para o produto
    )
    private List<ProdutoJPA> produtos;

    protected CardapioJPA() {} // O JPA precisa de um construtor vazio para criar o objeto ao ler do banco

    public long getId() {
        return id;
    }

    public void setAtual(boolean atual) {
        this.atual = atual;
    }

    // Converte só o id e o título, usado na lista de cardápios da UC1
    public CabecalhoCardapio paraCabecalho() {
        return new CabecalhoCardapio(id, titulo);
    }

    // Converte para a entidade do domínio, com o cabeçalho e todos os produtos
    public Cardapio paraDominio() {
        return new Cardapio(paraCabecalho(), produtos.stream()
            .map(produto -> produto.paraDominio())
            .toList());
    }
}