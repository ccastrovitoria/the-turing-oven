package com.turingoven.Aplicacao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.turingoven.Aplicacao.Responses.StatusPedidoResponse;
import com.turingoven.Dominio.Entidades.Pedido;
import com.turingoven.Dominio.Servicos.PedidoService;

/* UC7: NEW — Caso de uso Solicitar status de pedido, pede ao PedidoService o pedido com o número informado 
e devolve o status atual em um StatusPedidoResponse */

@Component // Anotação para indicar que esta classe é um componente gerenciado pelo Spring
public class SolicitarStatusPedidoUC {
    private PedidoService pedidoService;

    @Autowired
    public SolicitarStatusPedidoUC(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    /* Executa a UC7: busca o pedido e devolve o número e o status
    UC12: Só devolve o pedido se ele for do cliente que entrou no sistema

    run(long numero) → substituido → run(long numero, String cpfCliente)
    pedidoService.recuperaPedido(numero) → substituido → pedidoService.recuperaPedidoDoCliente(numero, cpfCliente) */

    public StatusPedidoResponse run(long numero, String cpfCliente) {
        Pedido pedido = pedidoService.recuperaPedidoDoCliente(numero, cpfCliente);
        return new StatusPedidoResponse(pedido.getId(), pedido.getStatus());
    }
}