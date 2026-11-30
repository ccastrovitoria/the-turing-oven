package com.turingoven.Aplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.turingoven.Aplicacao.Requests.SubmeterPedidoRequest;
import com.turingoven.Aplicacao.Requests.SubmeterPedidoRequest.ItemRequest;
import com.turingoven.Aplicacao.Responses.SubmeterPedidoResponse;
import com.turingoven.Dominio.Dados.EstoqueRepository;
import com.turingoven.Dominio.Entidades.Pedido;

/* UC6: NEW — Testes de integração do SubmeterPedidoUC, subindo o Spring com o banco H2 e os dados do data.sql 
(cliente 9001, 30 porções de cada ingrediente, imposto da lei 10001 e desconto Fidelidade), passando por 
PedidoService, EstoqueService, ImpostoService, descontos e repositórios JPA
O @Transactional desfaz o que cada teste gravou, assim todo teste começa com o banco igual ao data.sql

Casos de teste:
CT1 — 2 calabresas + 1 margherita → APROVADO, com número gerado, valor 15000, desconto 0, imposto 1500 e cobrado 16500
CT2 — Pedido aprovado → o estoque do disco de pizza cai de 30 para 27
CT3 — 40 calabresas → negado, com a calabresa na lista de indisponíveis e o pedido continua NOVO e sem número
CT4 — Endereço vazio → usa o endereço do cadastro do cliente
CT5 — Endereço informado → usa o endereço informado
CT6 — Calabresa enviada duas vezes (1 + 2) → um item só, com 3 unidades
CT7 — Cliente que não existe → erro
CT8 — Produto que não existe → erro
CT9 — Pedido sem itens → erro */

@SpringBootTest // Sobe a aplicação inteira para o teste, como no ./mvnw spring-boot:run
@Transactional // Desfaz no banco tudo o que cada teste gravou
class SubmeterPedidoUCIntegracaoTest {
    private static final String CPF = "9001"; // Huguinho Pato, do data.sql
    private static final long DISCO_DE_PIZZA = 1;

    @Autowired // O Spring entrega o caso de uso de verdade, com todas as dependências
    private SubmeterPedidoUC submeterPedidoUC;

    @Autowired
    private EstoqueRepository estoqueRepository;

    // Pedido padrão do roteiro: 2 calabresas (produto 1) e 1 margherita (produto 3)
    private SubmeterPedidoRequest pedidoPadrao(String endereco) {
        return new SubmeterPedidoRequest(endereco, List.of(new ItemRequest(1, 2), new ItemRequest(3, 1)));
    }

    @Test // CT1
    void pedidoComEstoqueEAprovadoComValoresCalculados() {
        SubmeterPedidoResponse resposta = submeterPedidoUC.run(CPF, pedidoPadrao(""));
        Pedido pedido = resposta.getPedido();

        assertTrue(resposta.isAprovado());
        assertEquals(Pedido.Status.APROVADO, pedido.getStatus());
        assertTrue(pedido.getId() > 0); // O banco gerou o número
        assertEquals(15000.0, pedido.getValor(), 0.001);
        assertEquals(0.0, pedido.getDesconto(), 0.001); // Fidelidade: cliente ainda não tem mais de 3 pedidos
        assertEquals(1500.0, pedido.getImpostos(), 0.001);
        assertEquals(16500.0, pedido.getValorCobrado(), 0.001);
    }

    @Test // CT2
    void pedidoAprovadoDescontaEstoque() {
        submeterPedidoUC.run(CPF, pedidoPadrao(""));
        assertEquals(27, estoqueRepository.recuperaPorIngrediente(DISCO_DE_PIZZA).getQuantidade());
    }

    @Test // CT3
    void pedidoSemEstoqueENegado() {
        SubmeterPedidoResponse resposta = submeterPedidoUC.run(CPF,
            new SubmeterPedidoRequest("", List.of(new ItemRequest(1, 40))));

        assertFalse(resposta.isAprovado());
        assertEquals("Pizza calabresa", resposta.getItensIndisponiveis().getFirst().getDescricao());
        assertEquals(Pedido.Status.NOVO, resposta.getPedido().getStatus());
        assertEquals(0, resposta.getPedido().getId()); // Pedido negado não é salvo
    }

    @Test // CT4
    void enderecoVazioUsaEnderecoDoCadastro() {
        SubmeterPedidoResponse resposta = submeterPedidoUC.run(CPF, pedidoPadrao(""));
        assertEquals("Rua das Flores, 100", resposta.getPedido().getEnderecoEntrega());
    }

    @Test // CT5
    void enderecoInformadoEUsado() {
        SubmeterPedidoResponse resposta = submeterPedidoUC.run(CPF, pedidoPadrao("Rua do Trabalho, 50"));
        assertEquals("Rua do Trabalho, 50", resposta.getPedido().getEnderecoEntrega());
    }

    @Test // CT6
    void produtoRepetidoViraUmItemSo() {
        SubmeterPedidoResponse resposta = submeterPedidoUC.run(CPF,
            new SubmeterPedidoRequest("", List.of(new ItemRequest(1, 1), new ItemRequest(1, 2))));

        assertEquals(1, resposta.getPedido().getItens().size());
        assertEquals(3, resposta.getPedido().getItens().getFirst().getQuantidade());
    }

    @Test // CT7
    void clienteInexistenteGeraErro() {
        assertThrows(IllegalArgumentException.class, () -> submeterPedidoUC.run("0000", pedidoPadrao("")));
    }

    @Test // CT8
    void produtoInexistenteGeraErro() {
        assertThrows(IllegalArgumentException.class, () -> submeterPedidoUC.run(CPF,
            new SubmeterPedidoRequest("", List.of(new ItemRequest(99, 1)))));
    }

    @Test // CT9
    void pedidoSemItensGeraErro() {
        assertThrows(IllegalArgumentException.class, () -> submeterPedidoUC.run(CPF,
            new SubmeterPedidoRequest("", List.of())));
    }
}