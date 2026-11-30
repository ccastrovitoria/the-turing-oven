package com.turingoven.Dominio.Servicos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.turingoven.Dominio.Entidades.Cliente;
import com.turingoven.Dominio.Entidades.ItemPedido;
import com.turingoven.Dominio.Entidades.Pedido;
import com.turingoven.Dominio.Entidades.Produto;
import com.turingoven.Dominio.Entidades.Receita;

/* UC3: NEW — Testes unitários das políticas de desconto, criando cada política direto, sem iniciar o
Spring nem o banco de dados (valores em centavos)

Casos de teste:
CT1 — Fidelidade com 4 pedidos nos últimos 20 dias e pedido de R$ 100,00 → desconto de R$ 7,00 (7%)
CT2 — Fidelidade com exatamente 3 pedidos → sem desconto (precisa ter mais de 3)
CT3 — PromocaoVerao com pedido de R$ 100,00 → desconto de R$ 10,00 (10%), sem olhar a quantidade de pedidos
CT4 — PromocaoDiaDosPais com 1 item de R$ 100,00 e 2 itens de R$ 50,00 → desconto de R$ 30,00 (15% de R$ 200,00)
CT5 — Desconto com centavos quebrados é arredondado → 7% de R$ 55,55 = 388,85 centavos → 389 centavos
CT6 — Pedido nulo → erro nas três políticas */

class PoliticaDescontoTest {

    // Monta um pedido com um único item, do preço e da quantidade informados
    private Pedido criaPedido(int preco, int quantidade) {
        return criaPedido(List.of(criaItem(preco, quantidade)));
    }

    // Monta um pedido com a lista de itens informada
    private Pedido criaPedido(List<ItemPedido> itens) {
        Cliente cliente = new Cliente("11111111111", "Cliente Teste", "51999999999", "Rua Teste, 1", "teste@email.com");
        return new Pedido(0, cliente, "Rua Teste, 1", LocalDateTime.now(), null, itens,
            Pedido.Status.NOVO, 0, 0, 0, 0);
    }

    // Monta um item com um produto de preço fixo, a receita não importa para o desconto
    private ItemPedido criaItem(int preco, int quantidade) {
        Receita receita = new Receita(1, "Receita Teste", List.of());
        Produto produto = new Produto(1, "Produto Teste", receita, preco);
        return new ItemPedido(produto, quantidade);
    }

    @Test // CT1
    void fidelidadeComMaisDeTresPedidosDaSetePorCento() {
        PoliticaDesconto politica = new DescontoFidelidade();
        assertEquals(700, politica.calcularDesconto(criaPedido(10000, 1), 4));
    }

    @Test // CT2
    void fidelidadeComTresPedidosNaoDaDesconto() {
        PoliticaDesconto politica = new DescontoFidelidade();
        assertEquals(0, politica.calcularDesconto(criaPedido(10000, 1), 3));
    }

    @Test // CT3
    void promocaoVeraoDaDezPorCento() {
        PoliticaDesconto politica = new PromocaoVerao();
        assertEquals(1000, politica.calcularDesconto(criaPedido(10000, 1), 0));
    }

    @Test // CT4
    void promocaoDiaDosPaisDaQuinzePorCentoSobreTodosOsItens() {
        PoliticaDesconto politica = new PromocaoDiaDosPais();
        Pedido pedido = criaPedido(List.of(criaItem(10000, 1), criaItem(5000, 2)));
        assertEquals(3000, politica.calcularDesconto(pedido, 0));
    }

    @Test // CT5
    void descontoComCentavosQuebradosEArredondado() {
        PoliticaDesconto politica = new DescontoFidelidade();
        assertEquals(389, politica.calcularDesconto(criaPedido(5555, 1), 4));
    }

    @Test // CT6
    void pedidoNuloGeraErro() {
        assertThrows(IllegalArgumentException.class, () -> new DescontoFidelidade().calcularDesconto(null, 4));
        assertThrows(IllegalArgumentException.class, () -> new PromocaoVerao().calcularDesconto(null, 0));
        assertThrows(IllegalArgumentException.class, () -> new PromocaoDiaDosPais().calcularDesconto(null, 0));
    }
}
