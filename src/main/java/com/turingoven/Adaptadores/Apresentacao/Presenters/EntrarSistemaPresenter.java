package com.turingoven.Adaptadores.Apresentacao.Presenters;

// UC12: NEW — Organiza a resposta de quem entrou no sistema: o token para as próximas requisições, o e-mail e o perfil
public record EntrarSistemaPresenter(String token, String email, String perfil) {}
