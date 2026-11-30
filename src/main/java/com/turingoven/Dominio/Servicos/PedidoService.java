package com.turingoven.Dominio.Servicos;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.turingoven.Dominio.Dados.ClientesRepository;
import com.turingoven.Dominio.Dados.PedidosRepository;
import com.turingoven.Dominio.Dados.ProdutosRepository;
import com.turingoven.Dominio.Entidades.Cliente;
import com.turingoven.Dominio.Entidades.ItemPedido;
import com.turingoven.Dominio.Entidades.Pedido;
import com.turingoven.Dominio.Entidades.Produto;

/* UC6: NEW — Verifica a consistência do pedido (cliente e produtos existem), confere o estoque com o EstoqueService 
e calcula os valores com o ImpostoService, salvando no banco apenas os pedidos aprovados */

@Service // Informa ao Spring que essa classe representa um serviço e deve ser gerenciada por ele
public class PedidoService {
    private ClientesRepository clientesRepository;
    private ProdutosRepository produtosRepository;
    private PedidosRepository pedidosRepository;
    private EstoqueService estoqueService;
    private ImpostoService impostoService;
    private IPagamentoService pagamentoService;
    private ICozinhaService cozinhaService;
    private PoliticasDescontoService politicasDescontoService;

    /* UC9: Adicionados o pagamentoService e o cozinhaService no construtor e o método pagaPedido

    PedidoService(..., EstoqueService estoqueService, ImpostoService impostoService) → substituido → 
    PedidoService(..., EstoqueService estoqueService, ImpostoService impostoService, IPagamentoService pagamentoService, ICozinhaService cozinhaService) */

    /* UC3 e UC4: Adicionado o politicasDescontoService no construtor e o calculaValores passou a usar a política
    de desconto atual, com a quantidade de pedidos do cliente nos últimos 20 dias

    PedidoService(..., IPagamentoService pagamentoService, ICozinhaService cozinhaService) → substituido →
    PedidoService(..., IPagamentoService pagamentoService, ICozinhaService cozinhaService, PoliticasDescontoService politicasDescontoService)

    double desconto = 0; → substituido →
    double desconto = politicasDescontoService.obterPoliticaAtual().calcularDesconto(pedido, quantidadePedidosUltimos20Dias); */

    @Autowired
    public PedidoService(ClientesRepository clientesRepository, ProdutosRepository produtosRepository,
            PedidosRepository pedidosRepository, EstoqueService estoqueService, ImpostoService impostoService,
            IPagamentoService pagamentoService, ICozinhaService cozinhaService,
            PoliticasDescontoService politicasDescontoService) {
        this.clientesRepository = clientesRepository;
        this.produtosRepository = produtosRepository;
        this.pedidosRepository = pedidosRepository;
        this.estoqueService = estoqueService;
        this.impostoService = impostoService;
        this.pagamentoService = pagamentoService;
        this.cozinhaService = cozinhaService;
        this.politicasDescontoService = politicasDescontoService;
    }

    /* Monta um pedido com status NOVO a partir do CPF do cliente, do endereço de entrega e da quantidade 
    de cada produto (ID do produto → quantidade), se o endereço não for informado usa o do cadastro */

    public Pedido criaPedido(String cpfCliente, String enderecoEntrega, Map<Long, Integer> quantidades) {
        Cliente cliente = recuperaCliente(cpfCliente);
        List<ItemPedido> itens = montaItens(quantidades);

        String endereco = enderecoEntrega;
        if (endereco == null || endereco.isBlank()) {
            endereco = cliente.getEndereco();
        }

        return new Pedido(0, cliente, endereco, LocalDateTime.now(), null, itens,
            Pedido.Status.NOVO, 0, 0, 0, 0); // ID 0 e valores 0 porque ainda não foram gerados nem calculados
    }

    /* Retorna os produtos que não podem ser atendidos por falta de ingredientes, se a lista voltar vazia 
    o pedido foi aprovado, teve os valores calculados e foi salvo */

    @Transactional // Se algo falhar no meio, o desconto do estoque e o pedido salvo são desfeitos juntos
    public List<Produto> aprovaPedido(Pedido pedido) {
        List<Produto> semEstoque = estoqueService.verificaItensSemEstoque(pedido.getItens());

        if (!semEstoque.isEmpty()) {
            marcaIndisponiveis(semEstoque);
            return semEstoque; // Pedido negado, continua NOVO e não é salvo
        }

        estoqueService.baixaEstoque(pedido.getItens());
        calculaValores(pedido);
        pedido.setStatus(Pedido.Status.APROVADO);
        pedidosRepository.salva(pedido); // Salva e preenche o número do pedido
        return semEstoque; // Lista vazia, pedido aprovado
    }

     // UC7: Busca um pedido salvo pelo número e gera erro se ele não existir
    public Pedido recuperaPedido(long numero) {
        Pedido pedido = pedidosRepository.recuperaPorId(numero);
        if (pedido == null) {
            throw new IllegalArgumentException("Pedido não encontrado: " + numero);
        }
        return pedido;
    }

    /* UC12: Adicionado recuperaPedidoDoCliente, que só devolve o pedido se ele for do cliente que entrou no sistema,
    e o cancelaPedido e o pagaPedido passaram a usá-lo, assim ninguém consulta, cancela ou paga o pedido de outra pessoa

    cancelaPedido(long numero) → substituido → cancelaPedido(long numero, String cpfCliente)
    pagaPedido(long numero) → substituido → pagaPedido(long numero, String cpfCliente)
    recuperaPedido(numero) → substituido → recuperaPedidoDoCliente(numero, cpfCliente) */

    public Pedido recuperaPedidoDoCliente(long numero, String cpfCliente) {
        Pedido pedido = recuperaPedido(numero);
        if (!pedido.getCliente().getCpf().equals(cpfCliente)) {
            throw new SecurityException("O pedido " + numero + " não pertence ao cliente que entrou no sistema");
        }
        return pedido;
    }

    /* UC8: Cancela um pedido aprovado e ainda não pago, devolvendo os ingredientes ao estoque
    Pedidos com qualquer outro status não podem ser cancelados */

    @Transactional // A devolução do estoque e a mudança de status acontecem juntas ou nenhuma acontece
    public Pedido cancelaPedido(long numero, String cpfCliente) {
        Pedido pedido = recuperaPedidoDoCliente(numero, cpfCliente);

        if (pedido.getStatus() != Pedido.Status.APROVADO) {
            throw new IllegalStateException(
                "Só é possível cancelar pedidos aprovados e não pagos, o pedido " + numero + " está " + pedido.getStatus()
            );
        }

        estoqueService.devolveEstoque(pedido.getItens());
        pedido.setStatus(Pedido.Status.CANCELADO);
        pedidosRepository.atualizaStatus(numero, Pedido.Status.CANCELADO);
        return pedido;
    }

    /* Paga um pedido aprovado: confirma o pagamento, registra a data e hora, muda o status para PAGO e envia 
    o pedido para a fila da cozinha (a partir daqui ele não pode mais ser cancelado) */

    public Pedido pagaPedido(long numero, String cpfCliente) {
        Pedido pedido = recuperaPedidoDoCliente(numero, cpfCliente);

        if (pedido.getStatus() != Pedido.Status.APROVADO) {
            throw new IllegalStateException(
                "Só é possível pagar pedidos aprovados, o pedido " + numero + " está " + pedido.getStatus()
            );
        }
        if (!pagamentoService.efetuaPagamento(pedido)) {
            throw new IllegalStateException("Pagamento recusado para o pedido " + numero);
        }

        pedidosRepository.registraPagamento(numero, LocalDateTime.now());
        pedido.setStatus(Pedido.Status.PAGO);
        pedidosRepository.atualizaStatus(numero, Pedido.Status.PAGO);
        cozinhaService.chegadaDePedido(pedido); // A partir daqui a cozinha e a entrega mudam o status sozinhas
        return pedido;
    }

    /* UC10: Lista os pedidos do cliente entregues entre as duas datas, incluindo o dia inteiro das duas pontas
    (do início do dia inicial até o início do dia seguinte ao final) */

    public List<Pedido> listaEntregues(String cpfCliente, LocalDate inicio, LocalDate fim) {
        recuperaCliente(cpfCliente); // Gera erro se o cliente não existir
        if (inicio.isAfter(fim)) {
            throw new IllegalArgumentException("A data inicial precisa ser anterior ou igual à data final");
        }
        return pedidosRepository.recuperaEntreguesEntre(
            cpfCliente,
            inicio.atStartOfDay(), // 2026-11-29 → 2026-11-29 00:00
            fim.plusDays(1).atStartOfDay() // 2026-11-29 → 2026-11-30 00:00 (o dia 29 inteiro fica incluído)
        );
    }

    // Busca o cliente pelo CPF e gera erro se ele não estiver cadastrado
    private Cliente recuperaCliente(String cpf) {
        Cliente cliente = clientesRepository.recuperaPorCpf(cpf);
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não encontrado: " + cpf);
        }
        return cliente;
    }

    // Transforma cada ID de produto e quantidade em um ItemPedido, conferindo se o produto existe e a quantidade é válida
    private List<ItemPedido> montaItens(Map<Long, Integer> quantidades) {
        if (quantidades == null || quantidades.isEmpty()) {
            throw new IllegalArgumentException("O pedido precisa ter pelo menos um item");
        }

        List<ItemPedido> itens = new ArrayList<>();
        for (Map.Entry<Long, Integer> entrada : quantidades.entrySet()) {
            long idProduto = entrada.getKey();
            int quantidade = entrada.getValue();

            Produto produto = produtosRepository.recuperaProdutoPorid(idProduto);
            if (produto == null) {
                throw new IllegalArgumentException("Produto não encontrado: " + idProduto);
            }
            if (quantidade <= 0) {
                throw new IllegalArgumentException("Quantidade inválida para o produto: " + idProduto);
            }
            itens.add(new ItemPedido(produto, quantidade));
        }
        return itens;
    }

    // Marca no banco cada produto sem estoque como indisponível
    private void marcaIndisponiveis(List<Produto> produtos) {
        for (Produto produto : produtos) {
            produtosRepository.marcaIndisponivel(produto.getId());
        }
    }

    /* Calcula os valores do pedido conforme o enunciado: soma dos itens, menos o desconto, mais o imposto */

    private void calculaValores(Pedido pedido) {
        double valor = somaItens(pedido.getItens());
        int quantidadePedidosUltimos20Dias = pedidosRepository.contaPedidosDesde(
            pedido.getCliente().getCpf(),
            LocalDateTime.now().minusDays(20)
        );
        double desconto = politicasDescontoService.obterPoliticaAtual()
            .calcularDesconto(pedido, quantidadePedidosUltimos20Dias);
        double impostos = impostoService.calculaImposto(valor); // O imposto é sobre a soma dos itens
        double valorCobrado = valor - desconto + impostos;
        pedido.defineValores(valor, desconto, impostos, valorCobrado);
    }

    // Soma preço x quantidade de cada item (valores em centavos)
    private double somaItens(List<ItemPedido> itens) {
        double soma = 0;
        for (ItemPedido item : itens) {
            soma += item.getItem().getPreco() * item.getQuantidade();
        }
        return soma;
    }
}