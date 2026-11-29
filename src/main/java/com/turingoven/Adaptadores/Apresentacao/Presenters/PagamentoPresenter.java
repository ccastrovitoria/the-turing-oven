package com.turingoven.Adaptadores.Apresentacao.Presenters;

// UC9: NEW — Organiza a resposta do pagamento com o número do pedido, o status e a mensagem para o cliente
public record PagamentoPresenter(long numero, String status, String mensagem) {}