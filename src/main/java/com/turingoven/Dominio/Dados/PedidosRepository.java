package com.turingoven.Dominio.Dados;

import com.turingoven.Dominio.Entidades.Pedido;
import java.time.LocalDateTime;
import java.util.List;

/* UC6: NEW — Toda classe que implementar PedidosRepository precisa oferecer as operações abaixo, 
usadas para guardar e consultar os pedidos */

public interface PedidosRepository {

    // Guarda um pedido aprovado no banco e retorna o pedido com o número gerado
    Pedido salva(Pedido pedido);

    // UC7: Busca um pedido salvo pelo número, com cliente e itens, e retorna null se ele não existir
    Pedido recuperaPorId(long id);

    // UC8: Altera no banco o status do pedido informado
    void atualizaStatus(long id, Pedido.Status status);

     // UC9: Grava a data e hora em que o pedido foi pago
    void registraPagamento(long id, LocalDateTime dataHoraPagamento);

    // UC3: Conta os pedidos do cliente criados desde a data informada, sem contar os cancelados
    int contaPedidosDesde(String cpfCliente, LocalDateTime inicio);

    // UC10: Retorna os pedidos do cliente que ficaram ENTREGUE entre as duas datas e horas informadas
    List<Pedido> recuperaEntreguesEntre(String cpfCliente, LocalDateTime inicio, LocalDateTime fim);
}