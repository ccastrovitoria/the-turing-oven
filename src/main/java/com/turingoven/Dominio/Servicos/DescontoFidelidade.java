package com.turingoven.Dominio.Servicos;

import org.springframework.stereotype.Component;

import com.turingoven.Dominio.Entidades.Pedido;

// UC3: NEW — Política de desconto de 7% para clientes com mais de 3 pedidos nos últimos 20 dias
@Component // Informa ao Spring que essa classe representa um componente e deve ser gerenciada por ele
public class DescontoFidelidade implements PoliticaDesconto {

    private static final int LIMITE_PEDIDOS = 3;
    private static final double PERCENTUAL_DESCONTO = 0.07;

    @Override
    public String codigo() {
        return "Fidelidade";
    }

    @Override
    public String descricao() {
        return "7% de desconto para clientes com mais de 3 pedidos nos últimos 20 dias";
    }

    @Override
    public int calcularDesconto(Pedido pedido, int quantidadePedidosUltimos20Dias) {

        if (pedido == null) {
            throw new IllegalArgumentException("Pedido não pode ser nulo");
        }

        if (quantidadePedidosUltimos20Dias <= LIMITE_PEDIDOS) {
            return 0;
        }

        return pedido.getItens().stream()
            .mapToInt(itemPedido -> (int) Math.round(
                itemPedido.getItem().getPreco()
                * itemPedido.getQuantidade()
                * PERCENTUAL_DESCONTO))
            .sum();
    }
}
