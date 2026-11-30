package com.turingoven.Adaptadores.Dados;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import com.turingoven.Dominio.Entidades.Pedido;

// JPA: NEW — Representa uma linha da tabela historicoStatus: o pedido, o status e a data e hora da mudança (UC9)

@Entity // Indica ao JPA que esta classe corresponde a uma tabela do banco
@Table(name = "historicoStatus")
public class HistoricoStatusJPA {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // O banco gera o número de cada registro
    private Long id;

    @Column(name = "pedido_id")
    private long idPedido;

    @Enumerated(EnumType.STRING) // Grava o status como texto ("ENTREGUE")
    private Pedido.Status status;

    @Column(name = "data_hora")
    private LocalDateTime dataHora;

    protected HistoricoStatusJPA() {} // O JPA precisa de um construtor vazio para criar o objeto ao ler do banco

    public HistoricoStatusJPA(long idPedido, Pedido.Status status, LocalDateTime dataHora) {
        this.idPedido = idPedido;
        this.status = status;
        this.dataHora = dataHora;
    }
}