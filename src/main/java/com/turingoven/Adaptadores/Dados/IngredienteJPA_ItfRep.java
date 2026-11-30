package com.turingoven.Adaptadores.Dados;

import org.springframework.data.jpa.repository.JpaRepository;

// JPA: NEW — Interface que o Spring implementa sozinho para ler e gravar a tabela ingredientes
public interface IngredienteJPA_ItfRep extends JpaRepository<IngredienteJPA, Long> {
}