package com.turingoven.Dominio.Dados;

import com.turingoven.Dominio.Entidades.Cliente;

/* UC6: NEW — Toda classe que implementar ClientesRepository precisa oferecer as operações abaixo, 
usadas para identificar qual cliente fez o pedido */

public interface ClientesRepository {

    // Retorna o cliente que possui o CPF informado
    Cliente recuperaPorCpf(String cpf);

        /* UC11: Adicionados recuperaPorEmail (para não deixar dois clientes com o mesmo e-mail) 
    e cadastra (para salvar um cliente novo junto com a senha já criptografada) */

    // Retorna o cliente que possui o e-mail informado
    Cliente recuperaPorEmail(String email);

    // Salva um cliente novo com a senha já criptografada
    void cadastra(Cliente cliente, String senhaCriptografada);

        // UC12: Adicionado recuperaSenhaPorEmail, usado para conferir a senha na hora de entrar no sistema

    // Retorna a senha criptografada do cliente com esse e-mail (ou null se não existir)
    String recuperaSenhaPorEmail(String email);
}