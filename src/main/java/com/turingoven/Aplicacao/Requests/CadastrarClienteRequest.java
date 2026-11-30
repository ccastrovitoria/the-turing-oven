package com.turingoven.Aplicacao.Requests;

// UC11: NEW — Transporta os dados que o usuário envia para se cadastrar como cliente
public record CadastrarClienteRequest(String cpf, String nome, String celular, String endereco, String email, String senha) {
}