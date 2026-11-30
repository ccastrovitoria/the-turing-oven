package com.turingoven.Adaptadores.Dados;

import org.springframework.data.jpa.repository.JpaRepository;

// JPA: NEW — Interface que o Spring implementa sozinho para ler e gravar a tabela receitas
public interface ReceitaJPA_ItfRep extends JpaRepository<ReceitaJPA, Long> {
}