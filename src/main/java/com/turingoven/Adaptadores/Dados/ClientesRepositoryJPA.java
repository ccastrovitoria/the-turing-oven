package com.turingoven.Adaptadores.Dados;

import org.springframework.stereotype.Component;

import com.turingoven.Dominio.Dados.ClientesRepository;
import com.turingoven.Dominio.Entidades.Cliente;

/* JPA: NEW — Executa as operações exigidas pela interface ClientesRepository usando o ClienteJPA_ItfRep, 
substitui o ClientesRepositoryJDBC (removido, continua no histórico do git) */

@Component // Indica que esta classe é um componente gerenciado pelo Spring
public class ClientesRepositoryJPA implements ClientesRepository {
    private ClienteJPA_ItfRep clientes;

    public ClientesRepositoryJPA(ClienteJPA_ItfRep clientes) {
        this.clientes = clientes;
    }

    // Busca o cliente pelo CPF e converte para o domínio (null se não existir)
    @Override
    public Cliente recuperaPorCpf(String cpf) {
        return clientes.findById(cpf)
            .map(cliente -> cliente.paraDominio())
            .orElse(null);
    }

    // UC11: Busca o cliente pelo e-mail e converte para o domínio (null se não existir)
    @Override
    public Cliente recuperaPorEmail(String email) {
        ClienteJPA cliente = clientes.findByEmail(email);
        return cliente == null ? null : cliente.paraDominio();
    }

    // UC11: Monta o ClienteJPA com a senha criptografada e grava um cliente novo
    @Override
    public void cadastra(Cliente cliente, String senhaCriptografada) {
        clientes.save(new ClienteJPA(cliente, senhaCriptografada)); // O JPA gera o INSERT sozinho
    }

    // UC12: Busca só a senha criptografada do cliente com esse e-mail (null se não existir)
    @Override
    public String recuperaSenhaPorEmail(String email) {
        ClienteJPA cliente = clientes.findByEmail(email);
        return cliente == null ? null : cliente.getSenha();
    }
}