package com.turingoven.Aplicacao.Requests;

// UC12: NEW — Transporta o e-mail (usuário) e a senha que o cliente envia para entrar no sistema
public record EntrarSistemaRequest(String email, String senha) {
}