package com.turingoven.Adaptadores.Dados;

import org.springframework.data.jpa.repository.JpaRepository;

// JPA: NEW — Interface que o Spring implementa sozinho para gravar a tabela historicoStatus
public interface HistoricoStatusJPA_ItfRep extends JpaRepository<HistoricoStatusJPA, Long> {
}