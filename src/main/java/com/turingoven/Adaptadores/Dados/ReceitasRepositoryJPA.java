package com.turingoven.Adaptadores.Dados;

import org.springframework.stereotype.Component;

import com.turingoven.Dominio.Dados.ReceitasRepository;
import com.turingoven.Dominio.Entidades.Receita;

/* JPA: NEW — Executa as operações exigidas pela interface ReceitasRepository usando o ReceitaJPA_ItfRep, 
substitui o ReceitasRepositoryJDBC (removido, continua no histórico do git) */

@Component // Indica que esta classe é um componente gerenciado pelo Spring
public class ReceitasRepositoryJPA implements ReceitasRepository {
    private ReceitaJPA_ItfRep receitas;

    public ReceitasRepositoryJPA(ReceitaJPA_ItfRep receitas) {
        this.receitas = receitas;
    }

    // Busca a receita pelo ID, já com os ingredientes, e converte para o domínio (null se não existir)
    @Override
    public Receita recuperaReceita(long id) {
        return receitas.findById(id)
            .map(receita -> receita.paraDominio())
            .orElse(null);
    }
}