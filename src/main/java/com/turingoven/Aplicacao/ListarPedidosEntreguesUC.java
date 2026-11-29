package com.turingoven.Aplicacao;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.turingoven.Aplicacao.Responses.PedidosEntreguesResponse;
import com.turingoven.Dominio.Servicos.PedidoService;

/* UC10: NEW — Caso de uso Listar os pedidos entregues entre duas datas, pede ao PedidoService os pedidos do 
cliente entregues no período e devolve em um PedidosEntreguesResponse */

@Component // Anotação para indicar que esta classe é um componente gerenciado pelo Spring
public class ListarPedidosEntreguesUC {
    private PedidoService pedidoService;

    @Autowired
    public ListarPedidosEntreguesUC(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // Executa a UC10: busca os pedidos entregues do cliente entre as duas datas
    public PedidosEntreguesResponse run(String cpfCliente, LocalDate inicio, LocalDate fim) {
        return new PedidosEntreguesResponse(pedidoService.listaEntregues(cpfCliente, inicio, fim));
    }
}