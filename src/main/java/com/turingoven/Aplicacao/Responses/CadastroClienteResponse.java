package com.turingoven.Aplicacao.Responses;

import com.turingoven.Dominio.Entidades.Cliente;

// UC11: NEW — Transporta o cliente recém cadastrado para o Controller (a classe Cliente não tem senha)
public record CadastroClienteResponse(Cliente cliente) {
}