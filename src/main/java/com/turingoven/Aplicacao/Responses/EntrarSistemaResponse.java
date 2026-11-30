package com.turingoven.Aplicacao.Responses;

import com.turingoven.Dominio.Entidades.Cliente;

// UC12: NEW — Transporta o cliente que entrou no sistema para o Controller
public record EntrarSistemaResponse(Cliente cliente) {
}