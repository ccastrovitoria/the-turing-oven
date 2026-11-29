package com.turingoven.Adaptadores.Apresentacao.Presenters;

import java.util.List;

// UC6: NEW — Organiza o resultado da reposição para a resposta da API, com a descrição dos produtos reabilitados
public record ReposicaoEstoquePresenter(long idIngrediente, int quantidadeAtual, List<String> produtosReabilitados) {}