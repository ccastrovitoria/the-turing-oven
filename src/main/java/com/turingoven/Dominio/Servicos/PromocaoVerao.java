package com.turingoven.Dominio.Servicos;

import org.springframework.stereotype.Component;

import com.turingoven.Dominio.Entidades.Pedido;

// UC3: CLASSE NOVA — Política de desconto para promoção de verão
@Component
public class PromocaoVerao implements PoliticaDesconto {

    private static final double PERCENTUAL_DESCONTO = 0.10;

    @Override
    public String codigo() {
        return "PromocaoVerao";
    }

    @Override
    public String descricao() {
        return "10% de desconto na promoção de verão";
    }

    @Override
    public int calcularDesconto(Pedido pedido, int quantidadePedidosUltimos20Dias) {

        if (pedido == null) {
            throw new IllegalArgumentException("Pedido não pode ser nulo");
        }

        return pedido.getItens().stream()
            .mapToInt(itemPedido -> (int) Math.round(
                itemPedido.getItem().getPreco()
                * itemPedido.getQuantidade()
                * PERCENTUAL_DESCONTO))
            .sum();
    }
}
