package com.turingoven.Adaptadores.Dados;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.turingoven.Dominio.Entidades.Pedido;

/* JPA: NEW — Interface que o Spring implementa sozinho para ler e gravar a tabela pedidos, com duas consultas 
em JPQL, que é parecido com SQL mas usa os nomes das classes e atributos Java em vez das tabelas e colunas */

public interface PedidoJPA_ItfRep extends JpaRepository<PedidoJPA, Long> {

    // UC3: Conta os pedidos do cliente criados desde a data, sem contar os que têm o status informado (cancelados)
    @Query("SELECT COUNT(p) FROM PedidoJPA p " +
            "WHERE p.cliente.cpf = :cpf AND p.dataHoraCriacao >= :inicio AND p.status <> :cancelado")
    long contaDesde(@Param("cpf") String cpf, @Param("inicio") LocalDateTime inicio,
                    @Param("cancelado") Pedido.Status cancelado);

    // UC10: Pedidos do cliente que mudaram para o status informado (entregue) dentro do período, pelo histórico
    @Query("SELECT p FROM PedidoJPA p, HistoricoStatusJPA h " +
            "WHERE h.idPedido = p.id AND p.cliente.cpf = :cpf AND h.status = :entregue " +
            "AND h.dataHora >= :inicio AND h.dataHora < :fim ORDER BY h.dataHora")
    List<PedidoJPA> buscaEntreguesEntre(@Param("cpf") String cpf, @Param("entregue") Pedido.Status entregue,
                                        @Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);
}