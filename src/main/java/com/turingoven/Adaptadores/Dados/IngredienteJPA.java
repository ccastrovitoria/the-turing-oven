package com.turingoven.Adaptadores.Dados;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import com.turingoven.Dominio.Entidades.Ingrediente;

/* JPA: NEW — Representa uma linha da tabela ingredientes, o JPA lê e grava esta classe no banco sem 
precisar escrever SQL, e o método paraDominio converte para o Ingrediente usado pelos serviços */

@Entity // Indica ao JPA que esta classe corresponde a uma tabela do banco
@Table(name = "ingredientes") // Nome da tabela no schema.sql
public class IngredienteJPA {
    @Id // Chave primária da tabela
    private long id;
    private String descricao; // Mesmo nome da coluna, então o JPA liga sozinho

    protected IngredienteJPA() {} // O JPA precisa de um construtor vazio para criar o objeto ao ler do banco

    public long getId() {
        return id;
    }

    // Converte para a entidade do domínio
    public Ingrediente paraDominio() {
        return new Ingrediente(id, descricao);
    }
}