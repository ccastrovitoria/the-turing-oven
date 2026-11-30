package com.turingoven.Adaptadores.Dados;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import com.turingoven.Dominio.Entidades.ItemEstoque;

/* JPA: NEW — Representa uma linha da tabela itensEstoque: a quantidade de porções e o ingrediente ao qual 
ela pertence, ligado pela coluna ingrediente_id */

@Entity // Indica ao JPA que esta classe corresponde a uma tabela do banco
@Table(name = "itensEstoque")
public class ItemEstoqueJPA {
    @Id
    private long id;
    private int quantidade;

    @ManyToOne(fetch = FetchType.EAGER) // Muitos itens de estoque podem apontar para um ingrediente, e ele é carregado junto
    @JoinColumn(name = "ingrediente_id") // Coluna da chave estrangeira que liga ao ingrediente
    private IngredienteJPA ingrediente;

    protected ItemEstoqueJPA() {} // O JPA precisa de um construtor vazio para criar o objeto ao ler do banco

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    // Converte para a entidade do domínio, junto com o ingrediente
    public ItemEstoque paraDominio() {
        return new ItemEstoque(ingrediente.paraDominio(), quantidade);
    }
}