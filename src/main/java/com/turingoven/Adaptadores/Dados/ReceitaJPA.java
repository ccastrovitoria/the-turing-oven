package com.turingoven.Adaptadores.Dados;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import com.turingoven.Dominio.Entidades.Receita;

/* JPA: NEW — Representa uma linha da tabela receitas junto com seus ingredientes, que o JPA busca sozinho 
pela tabela de relacionamento receita_ingrediente */

@Entity // Indica ao JPA que esta classe corresponde a uma tabela do banco
@Table(name = "receitas")
public class ReceitaJPA {
    @Id
    private long id;
    private String titulo;

    @ManyToMany(fetch = FetchType.EAGER) // Uma receita tem vários ingredientes e um ingrediente está em várias receitas
    @JoinTable(
        name = "receita_ingrediente", // Tabela que liga as duas
        joinColumns = @JoinColumn(name = "receita_id"), // Coluna que aponta para esta receita
        inverseJoinColumns = @JoinColumn(name = "ingrediente_id") // Coluna que aponta para o ingrediente
    )
    private List<IngredienteJPA> ingredientes;

    protected ReceitaJPA() {} // O JPA precisa de um construtor vazio para criar o objeto ao ler do banco

    public List<IngredienteJPA> getIngredientes() {
        return ingredientes;
    }

    // Converte para a entidade do domínio, convertendo também cada ingrediente
    public Receita paraDominio() {
        return new Receita(id, titulo, ingredientes.stream()
            .map(ingrediente -> ingrediente.paraDominio())
            .toList());
    }
}