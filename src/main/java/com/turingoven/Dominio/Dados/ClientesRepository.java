package com.turingoven.Dominio.Dados;

import com.turingoven.Dominio.Entidades.Cliente;

/* UC6: NEW — Toda classe que implementar ClientesRepository precisa oferecer as operações abaixo, 
usadas para identificar qual cliente fez o pedido */

public interface ClientesRepository {

    // Retorna o cliente que possui o CPF informado
    Cliente recuperaPorCpf(String cpf);
}