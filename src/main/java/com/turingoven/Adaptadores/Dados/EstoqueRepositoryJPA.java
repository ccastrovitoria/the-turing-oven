package com.turingoven.Adaptadores.Dados;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.turingoven.Dominio.Dados.EstoqueRepository;
import com.turingoven.Dominio.Entidades.ItemEstoque;

/* JPA: NEW — Executa as operações exigidas pela interface EstoqueRepository usando o ItemEstoqueJPA_ItfRep, 
substitui o EstoqueRepositoryJDBC (removido, continua no histórico do git) */

@Component // Indica que esta classe é um componente gerenciado pelo Spring
public class EstoqueRepositoryJPA implements EstoqueRepository {
    private ItemEstoqueJPA_ItfRep itensEstoque;

    public EstoqueRepositoryJPA(ItemEstoqueJPA_ItfRep itensEstoque) { // O Spring entrega a interface já implementada
        this.itensEstoque = itensEstoque;
    }

    // Busca o item de estoque do ingrediente e converte para o domínio (null se não existir)
    @Override
    public ItemEstoque recuperaPorIngrediente(long idIngrediente) {
        ItemEstoqueJPA item = itensEstoque.findByIngredienteId(idIngrediente);
        return item == null ? null : item.paraDominio();
    }

    // Busca o item, altera a quantidade e salva de volta no banco
    @Override
    @Transactional // A leitura e a gravação acontecem juntas
    public void atualizaQuantidade(long idIngrediente, int quantidade) {
        ItemEstoqueJPA item = itensEstoque.findByIngredienteId(idIngrediente);
        if (item != null) {
            item.setQuantidade(quantidade);
            itensEstoque.save(item); // O JPA gera o UPDATE sozinho
        }
    }
}