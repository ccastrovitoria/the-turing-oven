package com.turingoven.Aplicacao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.turingoven.Aplicacao.Responses.StatusPedidoResponse;
import com.turingoven.Dominio.Entidades.Pedido;
import com.turingoven.Dominio.Servicos.PedidoService;

/* UC9: NEW — Caso de uso Pagar pedido, pede ao PedidoService o pagamento do pedido informado, que é então 
enviado para a cozinha, e devolve o número e o status em um StatusPedidoResponse */

@Component // Anotação para indicar que esta classe é um componente gerenciado pelo Spring
public class PagarPedidoUC {
    private PedidoService pedidoService;

    @Autowired
    public PagarPedidoUC(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // Executa a UC9: paga o pedido e devolve o número e o status atual
    public StatusPedidoResponse run(long numero) {
        Pedido pedido = pedidoService.pagaPedido(numero);
        return new StatusPedidoResponse(pedido.getId(), pedido.getStatus());
    }
}