package com.turingoven.Adaptadores.Apresentacao.Presenters;

// UC11: NEW — Organiza os dados do cliente cadastrado para a resposta da API (a senha nunca é devolvida)
public record ClientePresenter(String cpf, String nome, String celular, String endereco, String email) {}