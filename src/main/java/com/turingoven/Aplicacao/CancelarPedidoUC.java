package com.turingoven.Aplicacao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.turingoven.Aplicacao.Responses.StatusPedidoResponse;
import com.turingoven.Dominio.Entidades.Pedido;
import com.turingoven.Dominio.Servicos.PedidoService;

/* UC8: NEW — Caso de uso Cancelar pedido, pede ao PedidoService o cancelamento do pedido informado e 
devolve o novo status em um StatusPedidoResponse (o mesmo da UC7) */

@Component // Anotação para indicar que esta classe é um componente gerenciado pelo Spring
public class CancelarPedidoUC {
    private PedidoService pedidoService;

    @Autowired
    public CancelarPedidoUC(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    /* Executa a UC8: cancela o pedido e devolve o número e o status CANCELADO
    UC12: Só cancela se o pedido for do cliente que entrou no sistema

    run(long numero) → substituido → run(long numero, String cpfCliente) */

    public StatusPedidoResponse run(long numero, String cpfCliente) {
        Pedido pedido = pedidoService.cancelaPedido(numero, cpfCliente);
        return new StatusPedidoResponse(pedido.getId(), pedido.getStatus());
    }
}