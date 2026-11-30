package com.turingoven.Adaptadores.Dados;

import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.turingoven.Dominio.Dados.ProdutosRepository;
import com.turingoven.Dominio.Entidades.Produto;

/* JPA: NEW — Executa as operações exigidas pela interface ProdutosRepository usando o ProdutoJPA_ItfRep, 
substitui o ProdutosRepositoryJDBC (removido, continua no histórico do git), a receita de cada produto 
agora vem junto pelo JPA, sem precisar do ReceitasRepository */

@Component // Indica que esta classe é um componente gerenciado pelo Spring
public class ProdutosRepositoryJPA implements ProdutosRepository {
    private ProdutoJPA_ItfRep produtos;

    public ProdutosRepositoryJPA(ProdutoJPA_ItfRep produtos) {
        this.produtos = produtos;
    }

    // Busca o produto pelo ID e converte para o domínio (null se não existir)
    @Override
    public Produto recuperaProdutoPorid(long id) {
        return produtos.findById(id)
            .map(produto -> produto.paraDominio())
            .orElse(null);
    }

    // Busca os produtos do cardápio e converte cada um para o domínio
    @Override
    public List<Produto> recuperaProdutosCardapio(long id) {
        return produtos.buscaPorCardapio(id).stream()
            .map(produto -> produto.paraDominio())
            .toList();
    }

    @Override
    public void marcaIndisponivel(long id) {
        alteraDisponibilidade(id, false);
    }

    @Override
    public void marcaDisponivel(long id) {
        alteraDisponibilidade(id, true);
    }

    // Busca os produtos marcados como indisponíveis e converte cada um para o domínio
    @Override
    public List<Produto> recuperaIndisponiveis() {
        return produtos.findByDisponivelFalse().stream()
            .map(produto -> produto.paraDominio())
            .toList();
    }

    // Busca o produto, muda a disponibilidade e salva de volta no banco (não faz nada se ele não existir)
    @Transactional // A leitura e a gravação acontecem juntas
    private void alteraDisponibilidade(long id, boolean disponivel) {
        produtos.findById(id).ifPresent(produto -> {
            produto.setDisponivel(disponivel);
            produtos.save(produto); // O JPA gera o UPDATE sozinho
        });
    }
}