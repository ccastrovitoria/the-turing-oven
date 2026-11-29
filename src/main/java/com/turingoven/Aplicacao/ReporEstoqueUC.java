package com.turingoven.Aplicacao;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.turingoven.Aplicacao.Responses.ReposicaoEstoqueResponse;
import com.turingoven.Dominio.Entidades.Produto;
import com.turingoven.Dominio.Servicos.EstoqueService;

/* UC6: NEW — Repõe porções de um ingrediente no estoque e devolve a quantidade atual e os produtos que 
voltaram a ficar disponíveis */

@Component // Anotação para indicar que esta classe é um componente gerenciado pelo Spring
public class ReporEstoqueUC {
    private EstoqueService estoqueService;

    @Autowired
    public ReporEstoqueUC(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    // Repõe o estoque e monta a resposta com a quantidade atual e os produtos reabilitados
    public ReposicaoEstoqueResponse run(long idIngrediente, int quantidade) {
        List<Produto> reabilitados = estoqueService.repoeEstoque(idIngrediente, quantidade);
        int quantidadeAtual = estoqueService.consultaQuantidade(idIngrediente);
        return new ReposicaoEstoqueResponse(idIngrediente, quantidadeAtual, reabilitados);
    }
}