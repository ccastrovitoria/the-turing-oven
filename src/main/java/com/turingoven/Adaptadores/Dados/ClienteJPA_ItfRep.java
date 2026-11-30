package com.turingoven.Adaptadores.Dados;

import org.springframework.data.jpa.repository.JpaRepository;

// JPA: NEW — Interface que o Spring implementa sozinho para ler e gravar a tabela clientes
public interface ClienteJPA_ItfRep extends JpaRepository<ClienteJPA, String> { // A chave primária (cpf) é texto, por isso String

    // findBy + Email → SELECT ... WHERE email = ? (null se não encontrar)
    ClienteJPA findByEmail(String email);
}