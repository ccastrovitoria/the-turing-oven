package com.turingoven.Dominio.Servicos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.turingoven.Dominio.Dados.EstoqueRepository;
import com.turingoven.Dominio.Entidades.Ingrediente;
import com.turingoven.Dominio.Entidades.ItemEstoque;
import com.turingoven.Dominio.Entidades.ItemPedido;
import com.turingoven.Dominio.Entidades.Produto;

/* UC6: NEW — Verifica se o estoque tem ingredientes suficientes para os itens de um pedido e 
desconta as porções usadas quando o pedido é aprovado (cada ingrediente da receita gasta 1 porção por unidade) */

@Service // Informa ao Spring que essa classe representa um serviço e deve ser gerenciada por ele
public class EstoqueService {
    private EstoqueRepository estoqueRepository;

    @Autowired
    public EstoqueService(EstoqueRepository estoqueRepository) {
        this.estoqueRepository = estoqueRepository;
    }

    // Retorna os produtos do pedido que não podem ser atendidos (lista vazia significa que tudo pode ser preparado)
    public List<Produto> verificaItensSemEstoque(List<ItemPedido> itens) {
        Map<Long, Integer> porcoesNecessarias = calculaPorcoesNecessarias(itens);
        List<Produto> semEstoque = new ArrayList<>();

        for (ItemPedido item : itens) {
            if (!temIngredientesSuficientes(item.getItem(), porcoesNecessarias)) {
                semEstoque.add(item.getItem());
            }
        }
        return semEstoque;
    }

    // Desconta do estoque as porções de cada ingrediente usadas pelo pedido
    public void baixaEstoque(List<ItemPedido> itens) {
        Map<Long, Integer> porcoesNecessarias = calculaPorcoesNecessarias(itens);

        for (Map.Entry<Long, Integer> entrada : porcoesNecessarias.entrySet()) {
            long idIngrediente = entrada.getKey();
            int novaQuantidade = quantidadeDisponivel(idIngrediente) - entrada.getValue();
            estoqueRepository.atualizaQuantidade(idIngrediente, novaQuantidade);
        }
    }

    // UC8: Devolve ao estoque as porções que o pedido tinha usado, quando ele é cancelado
    public void devolveEstoque(List<ItemPedido> itens) {
        Map<Long, Integer> porcoesUsadas = calculaPorcoesNecessarias(itens);

        for (Map.Entry<Long, Integer> entrada : porcoesUsadas.entrySet()) {
            long idIngrediente = entrada.getKey();
            int novaQuantidade = quantidadeDisponivel(idIngrediente) + entrada.getValue();
            estoqueRepository.atualizaQuantidade(idIngrediente, novaQuantidade);
        }
    }

    /* Soma quantas porções de cada ingrediente o pedido inteiro precisa
    Exemplo: 2 calabresas + 1 margherita → disco de pizza: 3, calabresa: 2, oregano: 1 ... */

    private Map<Long, Integer> calculaPorcoesNecessarias(List<ItemPedido> itens) {
        Map<Long, Integer> porcoes = new HashMap<>(); // Guarda: ID do ingrediente → porções necessárias

        for (ItemPedido item : itens) {
            for (Ingrediente ingrediente : item.getItem().getReceita().getIngredientes()) {
                int somaAtual = porcoes.getOrDefault(ingrediente.getId(), 0); // Porções já somadas, ou 0 se ainda não apareceu
                porcoes.put(ingrediente.getId(), somaAtual + item.getQuantidade());
            }
        }
        return porcoes;
    }

    // Confere se cada ingrediente da receita do produto tem porções suficientes para o pedido inteiro
    private boolean temIngredientesSuficientes(Produto produto, Map<Long, Integer> porcoesNecessarias) {
        for (Ingrediente ingrediente : produto.getReceita().getIngredientes()) {
            if (porcoesNecessarias.get(ingrediente.getId()) > quantidadeDisponivel(ingrediente.getId())) {
                return false;
            }
        }
        return true;
    }

    // Consulta quantas porções do ingrediente existem no estoque (0 se ele não estiver cadastrado)
    private int quantidadeDisponivel(long idIngrediente) {
        ItemEstoque itemEstoque = estoqueRepository.recuperaPorIngrediente(idIngrediente);
        return itemEstoque == null ? 0 : itemEstoque.getQuantidade();
    }
}