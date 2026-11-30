package com.turingoven.Dominio.Servicos;

import org.springframework.stereotype.Component;

import com.turingoven.Dominio.Entidades.Pedido;

// UC3: CLASSE NOVA — Política de desconto para o Dia dos Pais
@Component
public class PromocaoDiaDosPais implements PoliticaDesconto {

    private static final double PERCENTUAL_DESCONTO = 0.15;

    @Override
    public String codigo() {
        return "PromocaoDiaDosPais";
    }

    @Override
    public String descricao() {
        return "15% de desconto na promoção do Dia dos Pais";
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
