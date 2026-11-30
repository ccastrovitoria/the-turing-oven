package com.turingoven.Adaptadores.Dados;

import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.turingoven.Dominio.Dados.CardapioRepository;
import com.turingoven.Dominio.Dados.ProdutosRepository;
import com.turingoven.Dominio.Entidades.CabecalhoCardapio;
import com.turingoven.Dominio.Entidades.Cardapio;
import com.turingoven.Dominio.Entidades.Produto;

/* JPA: NEW — Executa as operações exigidas pela interface CardapioRepository usando o CardapioJPA_ItfRep, 
substitui o CardapioRepositoryJDBC (removido, continua no histórico do git)

JPA — Java Persistence API liga classes Java a tabelas do banco (CardapioJPA ↔ cardapios), assim lemos e 
gravamos objetos em vez de escrever SQL, o JPA gera o SQL e usa o JDBC por baixo dos panos (por meio do Hibernate) */

@Component // Indica que esta classe é um componente gerenciado pelo Spring
public class CardapioRepositoryJPA implements CardapioRepository {
    private CardapioJPA_ItfRep cardapios;
    private ProdutosRepository produtosRepository;

    public CardapioRepositoryJPA(CardapioJPA_ItfRep cardapios, ProdutosRepository produtosRepository) {
        this.cardapios = cardapios;
        this.produtosRepository = produtosRepository;
    }

    // Busca o cardápio pelo ID, já com os produtos, e converte para o domínio (null se não existir)
    @Override
    public Cardapio recuperaPorId(long id) {
        return cardapios.findById(id)
            .map(cardapio -> cardapio.paraDominio())
            .orElse(null);
    }

    // Por enquanto retorna sempre a pizza de queijo e presunto como indicação do "chef", como no projeto do professor
    @Override
    public List<Produto> indicacoesDoChef() {
        return List.of(produtosRepository.recuperaProdutoPorid(2L));
    }

    // UC1: Busca todos os cardápios e converte cada um só para id e título
    @Override
    public List<CabecalhoCardapio> cardapiosDisponiveis() {
        return cardapios.findAll().stream()
            .map(cardapio -> cardapio.paraCabecalho())
            .toList();
    }

    /* UC2: Marca o cardápio informado como atual e todos os outros como não atuais, gerando erro se o 
    cardápio não existir */

    @Override
    @Transactional // Se algo falhar, nenhum cardápio é alterado
    public void definirCardapioAtual(long id) {
        if (!cardapios.existsById(id)) {
            throw new IllegalArgumentException("Cardápio não encontrado: " + id);
        }

        List<CardapioJPA> todos = cardapios.findAll();
        for (CardapioJPA cardapio : todos) {
            cardapio.setAtual(cardapio.getId() == id); // true só para o cardápio escolhido
        }
        cardapios.saveAll(todos); // O JPA gera um UPDATE para cada cardápio
    }

    // UC5: Busca o cardápio marcado como atual, gerando erro se nenhum foi definido
    @Override
    public Cardapio recuperaCardapioAtual() {
        CardapioJPA atual = cardapios.findByAtualTrue();
        if (atual == null) {
            throw new IllegalStateException("Nenhum cardápio atual foi definido.");
        }
        return atual.paraDominio();
    }
}