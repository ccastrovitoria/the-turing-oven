package com.turingoven.Adaptadores.Dados;

import java.util.List;

import org.springframework.stereotype.Component;

import com.turingoven.Dominio.Dados.IngredientesRepository;
import com.turingoven.Dominio.Entidades.Ingrediente;

/* JPA: NEW — Executa as operações exigidas pela interface IngredientesRepository usando o JPA, 
substitui o IngredientesRepositoryJDBC (removido, continua no histórico do git) */

@Component // Indica que esta classe é um componente gerenciado pelo Spring
public class IngredientesRepositoryJPA implements IngredientesRepository {
    private IngredienteJPA_ItfRep ingredientes;
    private ReceitaJPA_ItfRep receitas;

    public IngredientesRepositoryJPA(IngredienteJPA_ItfRep ingredientes, ReceitaJPA_ItfRep receitas) {
        this.ingredientes = ingredientes;
        this.receitas = receitas;
    }

    // Busca todos os ingredientes e converte cada um para o domínio
    @Override
    public List<Ingrediente> recuperaTodos() {
        return ingredientes.findAll().stream()
            .map(ingrediente -> ingrediente.paraDominio())
            .toList();
    }

    // Busca a receita e devolve os ingredientes dela (lista vazia se a receita não existir)
    @Override
    public List<Ingrediente> recuperaIngredientesReceita(long id) {
        return receitas.findById(id)
            .map(receita -> receita.getIngredientes().stream()
                .map(ingrediente -> ingrediente.paraDominio())
                .toList())
            .orElse(List.of());
    }
}