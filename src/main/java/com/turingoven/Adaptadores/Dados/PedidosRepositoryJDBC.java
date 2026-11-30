package com.turingoven.Adaptadores.Dados;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.turingoven.Dominio.Dados.ClientesRepository;
import com.turingoven.Dominio.Dados.PedidosRepository;
import com.turingoven.Dominio.Dados.ProdutosRepository;
import com.turingoven.Dominio.Entidades.ItemPedido;
import com.turingoven.Dominio.Entidades.Pedido;

/* UC6: NEW — Executa no banco de dados as operações exigidas pela interface PedidosRepository, 
guardando os pedidos na tabela pedidos e seus itens na tabela itensPedido */

@Component // Indica que esta classe é um componente gerenciado pelo Spring
public class PedidosRepositoryJDBC implements PedidosRepository {
    private JdbcTemplate jdbcTemplate;
    private ClientesRepository clientesRepository;
    private ProdutosRepository produtosRepository;

    /* UC7: Adicionados recuperaPorId e os métodos auxiliares recuperaItens e converteData, e o construtor 
    passou a receber ClientesRepository e ProdutosRepository para montar o pedido com cliente e produtos

    PedidosRepositoryJDBC(JdbcTemplate jdbcTemplate) → substituido → 
    PedidosRepositoryJDBC(JdbcTemplate jdbcTemplate, ClientesRepository clientesRepository, ProdutosRepository produtosRepository) */

    @Autowired // O Spring cria esta classe usando este construtor e entrega as dependências prontas
    public PedidosRepositoryJDBC(JdbcTemplate jdbcTemplate, ClientesRepository clientesRepository,
            ProdutosRepository produtosRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.clientesRepository = clientesRepository;
        this.produtosRepository = produtosRepository;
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
        registraHistorico(idPedido, pedido.getStatus()); // UC9: Registra o primeiro status do pedido no histórico
        return pedido;
    }

    // Busca a linha do pedido e monta o objeto Pedido, buscando também o cliente e os itens
    @Override
    public Pedido recuperaPorId(long id) {
        String sql = "SELECT id, cliente_cpf, endereco_entrega, status, data_hora_criacao, data_hora_pagamento, " +
                    "valor, desconto, impostos, valor_cobrado FROM pedidos WHERE id = ?";
        List<Pedido> pedidos = this.jdbcTemplate.query(
            sql,
            ps -> ps.setLong(1, id), // Substitui o ? pelo número do pedido
            (rs, rowNum) -> new Pedido(
                rs.getLong("id"),
                clientesRepository.recuperaPorCpf(rs.getString("cliente_cpf")), // Busca o cliente pelo CPF guardado
                rs.getString("endereco_entrega"),
                converteData(rs.getTimestamp("data_hora_criacao")),
                converteData(rs.getTimestamp("data_hora_pagamento")),
                recuperaItens(rs.getLong("id")),
                Pedido.Status.valueOf(rs.getString("status")), // Converte o texto "APROVADO" de volta para o enum
                rs.getDouble("valor"),
                rs.getDouble("impostos"),
                rs.getDouble("desconto"),
                rs.getDouble("valor_cobrado")
            )
        );
        return pedidos.isEmpty() ? null : pedidos.getFirst(); // Retorna null se não existir pedido com esse número
    }

    /* UC8: Grava o novo status do pedido no banco
       UC9: Também registra a mudança no histórico de status, com a data e hora */
    @Override
    public void atualizaStatus(long id, Pedido.Status status) {
        jdbcTemplate.update(
            "UPDATE pedidos SET status = ? WHERE id = ?",
            status.name(), // Grava o status como texto, por exemplo "CANCELADO"
            id
        );
        registraHistorico(id, status);
    }

    // Grava a data e hora do pagamento no pedido
    @Override
    public void registraPagamento(long id, LocalDateTime dataHoraPagamento) {
        jdbcTemplate.update(
            "UPDATE pedidos SET data_hora_pagamento = ? WHERE id = ?",
            Timestamp.valueOf(dataHoraPagamento), // Converte a data do Java para o formato do banco
            id
        );
    }

    // UC3: Conta os pedidos do cliente criados desde a data informada, sem os cancelados, usado pela DescontoFidelidade
    @Override
    public int contaPedidosDesde(String cpfCliente, LocalDateTime inicio) {
        return jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM pedidos WHERE cliente_cpf = ? AND data_hora_criacao >= ? AND status <> 'CANCELADO'",
            Integer.class,
            cpfCliente,
            Timestamp.valueOf(inicio)
        );
    }

    /* UC10: Busca no histórico os pedidos do cliente que mudaram para ENTREGUE dentro do período e monta 
    cada pedido completo com recuperaPorId */

    @Override
    public List<Pedido> recuperaEntreguesEntre(String cpfCliente, LocalDateTime inicio, LocalDateTime fim) {
        String sql = "SELECT p.id FROM pedidos p " +
                    "JOIN historicoStatus h ON h.pedido_id = p.id " + // Junta cada pedido com o seu histórico
                    "WHERE p.cliente_cpf = ? AND h.status = 'ENTREGUE' " +
                    "AND h.data_hora >= ? AND h.data_hora < ? " +
                    "ORDER BY h.data_hora";
        List<Long> ids = jdbcTemplate.queryForList(
            sql,
            Long.class, // Cada linha vira um número (o ID do pedido)
            cpfCliente,
            Timestamp.valueOf(inicio),
            Timestamp.valueOf(fim)
        );
        return ids.stream()
            .map(id -> recuperaPorId(id))
            .toList();
    }

    // Busca os itens do pedido e monta cada ItemPedido com o produto completo
    private List<ItemPedido> recuperaItens(long idPedido) {
        String sql = "SELECT produto_id, quantidade FROM itensPedido WHERE pedido_id = ?";
        return this.jdbcTemplate.query(
            sql,
            ps -> ps.setLong(1, idPedido),
            (rs, rowNum) -> new ItemPedido(
                produtosRepository.recuperaProdutoPorid(rs.getLong("produto_id")),
                rs.getInt("quantidade")
            )
        );
    }

    // Converte a data do banco para o formato do Java (o pagamento fica vazio até a UC9)
    private LocalDateTime converteData(Timestamp dataBanco) {
        return dataBanco == null ? null : dataBanco.toLocalDateTime();
    }

    // UC9: Registra no histórico o status do pedido com a data e hora atual
    private void registraHistorico(long idPedido, Pedido.Status status) {
        jdbcTemplate.update(
            "INSERT INTO historicoStatus (pedido_id, status, data_hora) VALUES (?, ?, ?)",
            idPedido,
            status.name(),
            Timestamp.valueOf(LocalDateTime.now())
        );
    }
}