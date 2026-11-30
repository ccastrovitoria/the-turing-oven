package com.turingoven.Aplicacao.Responses;

import java.util.List;

import com.turingoven.Dominio.Servicos.PoliticaDesconto;

// UC3: NEW — Transporta a lista de políticas de desconto disponíveis para o Controller
public record PoliticasDescontoResponse(List<PoliticaDesconto> politicas) {
}
