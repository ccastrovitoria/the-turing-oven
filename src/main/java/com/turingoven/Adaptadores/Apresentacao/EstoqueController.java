package com.turingoven.Adaptadores.Apresentacao;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.turingoven.Adaptadores.Apresentacao.Presenters.ReposicaoEstoquePresenter;
import com.turingoven.Aplicacao.ReporEstoqueUC;
import com.turingoven.Aplicacao.Responses.ReposicaoEstoqueResponse;

// UC6: NEW — Recebe as requisições HTTP relacionadas ao estoque e encaminha ao caso de uso apropriado

@RestController
@RequestMapping("/estoque")
public class EstoqueController {
    private final ReporEstoqueUC reporEstoqueUC;

    public EstoqueController(ReporEstoqueUC reporEstoqueUC) {
        this.reporEstoqueUC = reporEstoqueUC;
    }

    /* @PutMapping("/{idIngrediente}/repor") indica que, quando alguém fizer uma requisição PUT para 
    /estoque/{idIngrediente}/repor?quantidade=N, este método será executado */

    @PutMapping("/{idIngrediente}/repor")
    @CrossOrigin("*")
    public ReposicaoEstoquePresenter reporEstoque(@PathVariable("idIngrediente") long idIngrediente,
            @RequestParam("quantidade") int quantidade) { // RequestParam pega o valor depois do ? na URL
        ReposicaoEstoqueResponse response = reporEstoqueUC.run(idIngrediente, quantidade);
        List<String> reabilitados = response.produtosReabilitados().stream()
            .map(produto -> produto.getDescricao()) // Pega só a descrição de cada produto reabilitado
            .toList();
        return new ReposicaoEstoquePresenter(response.idIngrediente(), response.quantidadeAtual(), reabilitados);
    }

    // Quando a quantidade é inválida ou o ingrediente não existe, devolve o erro 400 com a mensagem
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String trataErroDoEstoque(IllegalArgumentException erro) {
        return erro.getMessage();
    }
}