package com.turingoven.Adaptadores.Dados;

import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import com.turingoven.Dominio.Entidades.ItemPedido;

/* JPA: NEW — Representa uma linha da tabela itensPedido (o produto e a quantidade), não é uma tabela 
independente porque cada item só existe dentro de um pedido, por isso é @Embeddable e fica guardado 
dentro do PedidoJPA */

@Embeddable // Indica que esta classe é guardada dentro de outra (PedidoJPA), e não sozinha
public class ItemPedidoJPA {
    @ManyToOne(fetch = FetchType.EAGER) // Cada item aponta para um produto, carregado junto
    @JoinColumn(name = "produto_id")
    private ProdutoJPA produto;
    private int quantidade;

    protected ItemPedidoJPA() {} // O JPA precisa de um construtor vazio para criar o objeto ao ler do banco

    public ItemPedidoJPA(ProdutoJPA produto, int quantidade) {
        this.produto = produto;
        this.quantidade = quantidade;
    }

    // Converte para a entidade do domínio, junto com o produto
    public ItemPedido paraDominio() {
        return new ItemPedido(produto.paraDominio(), quantidade);
    }
}