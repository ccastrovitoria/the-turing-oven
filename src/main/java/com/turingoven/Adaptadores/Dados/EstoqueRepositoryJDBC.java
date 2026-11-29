package com.turingoven.Adaptadores.Dados;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.turingoven.Dominio.Dados.EstoqueRepository;
import com.turingoven.Dominio.Entidades.Ingrediente;
import com.turingoven.Dominio.Entidades.ItemEstoque;

/* UC6: NEW — Executa no banco de dados as operações exigidas pela interface EstoqueRepository, 
consultando e alterando a quantidade de porções de cada ingrediente na tabela itensEstoque */

@Component // Indica que esta classe é um componente gerenciado pelo Spring
public class EstoqueRepositoryJDBC implements EstoqueRepository {
    private JdbcTemplate jdbcTemplate;

    @Autowired // O Spring cria esta classe usando este construtor e entrega o JdbcTemplate pronto
    public EstoqueRepositoryJDBC(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Busca o ingrediente junto com a quantidade de porções que existe dele no estoque
    @Override
    public ItemEstoque recuperaPorIngrediente(long idIngrediente) {
        String sql= "SELECT i.id, i.descricao, e.quantidade " +
                    "FROM itensEstoque e " +
                    "JOIN ingredientes i ON e.ingrediente_id = i.id " +
                    "WHERE e.ingrediente_id = ?";
        List<ItemEstoque> itens = this.jdbcTemplate.query(
            sql,
            ps -> ps.setLong(1, idIngrediente), // Substitui o ? pelo ID do ingrediente
            (rs, rowNum) -> new ItemEstoque(
                new Ingrediente(rs.getLong("id"), rs.getString("descricao")),
                rs.getInt("quantidade")
            ) // Transforma a linha retornada em um ItemEstoque com seu Ingrediente
        );
        return itens.isEmpty() ? null : itens.getFirst(); // Retorna null se o ingrediente não estiver no estoque
    }

    // Grava a nova quantidade de porções do ingrediente no estoque
    @Override
    public void atualizaQuantidade(long idIngrediente, int quantidade) {
        jdbcTemplate.update(
            "UPDATE itensEstoque SET quantidade = ? WHERE ingrediente_id = ?",
            quantidade, // Substitui o primeiro ? pela nova quantidade
            idIngrediente // Substitui o segundo ? pelo ID do ingrediente
        );
    }
}