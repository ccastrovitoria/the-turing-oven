package com.turingoven.Aplicacao.Responses;

import com.turingoven.Dominio.Entidades.Usuario;

/* UC12: NEW — Transporta o token e o usuário que entrou no sistema para o Controller

EntrarSistemaResponse(Cliente cliente) → substituido → EntrarSistemaResponse(String token, Usuario usuario) */

public record EntrarSistemaResponse(String token, Usuario usuario) {
}
