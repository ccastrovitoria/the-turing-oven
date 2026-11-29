package com.turingoven.Aplicacao.Responses;

import java.util.List;

import com.turingoven.Dominio.Entidades.Produto;

// UC6: NEW — Transporta o resultado da reposição: o ingrediente, a quantidade atual e os produtos reabilitados
public record ReposicaoEstoqueResponse(long idIngrediente, int quantidadeAtual, List<Produto> produtosReabilitados) {
}