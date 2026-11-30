package com.turingoven.Aplicacao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.turingoven.Aplicacao.Requests.SubmeterPedidoRequest;
import com.turingoven.Aplicacao.Responses.SubmeterPedidoResponse;
import com.turingoven.Dominio.Entidades.Pedido;
import com.turingoven.Dominio.Entidades.Produto;
import com.turingoven.Dominio.Servicos.PedidoService;

/* UC6: NEW — Caso de uso Submeter pedido para aprovação, recebe os dados enviados pelo cliente, pede ao 
PedidoService para criar e aprovar o pedido e devolve o resultado em um SubmeterPedidoResponse */

@Component // Anotação para indicar que esta classe é um componente gerenciado pelo Spring
public class SubmeterPedidoUC {
    private PedidoService pedidoService;

    @Autowired
    public SubmeterPedidoUC(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    /* Executa a UC6: cria o pedido NOVO, tenta aprovar e devolve o pedido junto com os itens sem estoque
    UC12: O CPF passou a vir do cliente que entrou no sistema, e não mais do corpo da requisição

    run(SubmeterPedidoRequest request) → substituido → run(String cpfCliente, SubmeterPedidoRequest request)
    request.cpfCliente() → substituido → cpfCliente */

    public SubmeterPedidoResponse run(String cpfCliente, SubmeterPedidoRequest request) {
        Map<Long, Integer> quantidades = somaQuantidades(request.itens());

        Pedido pedido = pedidoService.criaPedido(cpfCliente, request.enderecoEntrega(), quantidades);
        List<Produto> itensIndisponiveis = pedidoService.aprovaPedido(pedido);

        return new SubmeterPedidoResponse(pedido, itensIndisponiveis);
    }

    /* Junta as quantidades quando o mesmo produto aparece mais de uma vez no pedido
    Exemplo: calabresa 1 + calabresa 2 → calabresa 3 */

    private Map<Long, Integer> somaQuantidades(List<SubmeterPedidoRequest.ItemRequest> itens) {
        Map<Long, Integer> quantidades = new HashMap<>(); // Guarda: ID do produto → quantidade total
        if (itens == null) {
            return quantidades; // Sem itens, o PedidoService avisa que o pedido precisa de pelo menos um
        }

        for (SubmeterPedidoRequest.ItemRequest item : itens) {
            int somaAtual = quantidades.getOrDefault(item.idProduto(), 0); // Quantidade já somada, ou 0 se ainda não apareceu
            quantidades.put(item.idProduto(), somaAtual + item.quantidade());
        }
        return quantidades;
    }
}