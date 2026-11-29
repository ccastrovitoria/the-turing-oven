package com.turingoven.Dominio.Entidades;

import java.time.LocalDateTime;
import java.util.List;

public class Pedido {
    public enum Status {
        NOVO,
        APROVADO,
        PAGO,
        AGUARDANDO,
        PREPARACAO,
        PRONTO,
        TRANSPORTE,
        ENTREGUE,
        CANCELADO // UC8: Pedido aprovado que o cliente cancelou antes de pagar
    }
    private long id;
    private Cliente cliente;

    /* UC6: Adicionados enderecoEntrega, dataHoraCriacao, setId e defineValores, e o construtor passou a 
    receber o endereço de entrega e a data e hora de criação

    Pedido(long id, Cliente cliente, LocalDateTime dataHoraPagamento, ...) → substituido → 
    Pedido(long id, Cliente cliente, String enderecoEntrega, LocalDateTime dataHoraCriacao, LocalDateTime dataHoraPagamento, ...) */

    // Endereço informado pelo cliente no final do pedido, guardado para manter o histórico de entrega
    private String enderecoEntrega;

    // Data e hora em que o pedido foi submetido, usada no desconto de fidelidade e na UC10
    private LocalDateTime dataHoraCriacao;

    private LocalDateTime dataHoraPagamento;
    private List<ItemPedido> itens;
    private Status status;
    private double valor;
    private double impostos;
    private double desconto;
    private double valorCobrado;

    public Pedido(long id, Cliente cliente, String enderecoEntrega, LocalDateTime dataHoraCriacao,
            LocalDateTime dataHoraPagamento, List<ItemPedido> itens, Pedido.Status status,
            double valor, double impostos, double desconto, double valorCobrado) {
        this.id = id;
        this.cliente = cliente;
        this.enderecoEntrega = enderecoEntrega;
        this.dataHoraCriacao = dataHoraCriacao;
        this.dataHoraPagamento = dataHoraPagamento;
        this.itens = itens;
        this.status = status;
        this.valor = valor;
        this.impostos = impostos;
        this.desconto = desconto;
        this.valorCobrado = valorCobrado;
    }

    public long getId() {
        return id;
    }

    // Recebe o número do pedido gerado pelo banco depois que o PedidosRepository salva o pedido
    public void setId(long id) {
        this.id = id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public String getEnderecoEntrega() {
        return enderecoEntrega;
    }

    public LocalDateTime getDataHoraCriacao() {
        return dataHoraCriacao;
    }

    public LocalDateTime getDataHoraPagamento() {
        return dataHoraPagamento;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status){
        this.status = status;
    }

    public double getValor() {
        return valor;
    }

    public double getImpostos() {
        return impostos;
    }

    public double getDesconto() {
        return desconto;
    }

    public double getValorCobrado() {
        return valorCobrado;
    }

    // Preenche os quatro valores juntos depois que o PedidoService calcula, para a conta nunca ficar inconsistente
    public void defineValores(double valor, double desconto, double impostos, double valorCobrado) {
        this.valor = valor;
        this.desconto = desconto;
        this.impostos = impostos;
        this.valorCobrado = valorCobrado;
    }
}