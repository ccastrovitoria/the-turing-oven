package com.turingoven.Adaptadores.Dados;

import org.springframework.data.jpa.repository.JpaRepository;

// JPA: NEW — Interface que o Spring implementa sozinho para ler e gravar a tabela cardapios
public interface CardapioJPA_ItfRep extends JpaRepository<CardapioJPA, Long> {

    // findBy + Atual + True → SELECT ... WHERE atual = true (null se nenhum for o atual)
    CardapioJPA findByAtualTrue();
}