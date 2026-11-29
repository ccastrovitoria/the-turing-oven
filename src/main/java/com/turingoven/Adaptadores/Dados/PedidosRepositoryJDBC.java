package com.turingoven.Adaptadores.Dados;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.turingoven.Dominio.Dados.PedidosRepository;
import com.turingoven.Dominio.Entidades.ItemPedido;
import com.turingoven.Dominio.Entidades.Pedido;

/* UC6: NEW — Executa no banco de dados as operações exigidas pela interface PedidosRepository, 
guardando os pedidos na tabela pedidos e seus itens na tabela itensPedido */

@Component // Indica que esta classe é um componente gerenciado pelo Spring
public class PedidosRepositoryJDBC implements PedidosRepository {
    private JdbcTemplate jdbcTemplate;

    @Autowired // Indica qual construtor o Spring deve usar para injetar as dependências
    public PedidosRepositoryJDBC(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /* Guarda primeiro o pedido para o banco gerar o número dele, depois guarda cada item usando esse 
    número, e por fim informa o número ao pedido */

    @Override
    @Transactional // Se a gravação de algum item falhar, o pedido inteiro é desfeito
    public Pedido salva(Pedido pedido) {
        String sql = "INSERT INTO pedidos (cliente_cpf, endereco_entrega, status, data_hora_criacao, " +
                    "valor, desconto, impostos, valor_cobrado) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder(); // Guarda o número que o banco gerar para o pedido

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[] {"ID"}); // Pede ao banco que devolva a coluna ID gerada
            ps.setString(1, pedido.getCliente().getCpf());
            ps.setString(2, pedido.getEnderecoEntrega());
            ps.setString(3, pedido.getStatus().name()); // Grava o status como texto, por exemplo "APROVADO"
            ps.setTimestamp(4, Timestamp.valueOf(pedido.getDataHoraCriacao())); // Converte a data do Java para o formato do banco
            ps.setDouble(5, pedido.getValor());
            ps.setDouble(6, pedido.getDesconto());
            ps.setDouble(7, pedido.getImpostos());
            ps.setDouble(8, pedido.getValorCobrado());
            return ps;
        }, keyHolder);

        long idPedido = Objects.requireNonNull(keyHolder.getKey()).longValue(); // Pega o número gerado, ou gera erro se o banco não devolveu

        // Guarda cada item do pedido ligado ao número gerado
        for (ItemPedido item : pedido.getItens()) {
            jdbcTemplate.update(
                "INSERT INTO itensPedido (pedido_id, produto_id, quantidade) VALUES (?, ?, ?)",
                idPedido,
                item.getItem().getId(),
                item.getQuantidade()
            );
        }

        pedido.setId(idPedido); // Informa ao pedido o número gerado pelo banco
        return pedido;
    }
}