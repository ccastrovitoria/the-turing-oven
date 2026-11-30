package com.turingoven.Adaptadores.Dados;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.turingoven.Dominio.Dados.PedidosRepository;
import com.turingoven.Dominio.Entidades.ItemPedido;
import com.turingoven.Dominio.Entidades.Pedido;

/* JPA: NEW — Executa as operações exigidas pela interface PedidosRepository usando o JPA, substitui o 
PedidosRepositoryJDBC (removido, continua no histórico do git), toda mudança de status também é registrada 
no historicoStatus (UC9) */

@Component // Indica que esta classe é um componente gerenciado pelo Spring
public class PedidosRepositoryJPA implements PedidosRepository {
    private PedidoJPA_ItfRep pedidos;
    private HistoricoStatusJPA_ItfRep historicos;
    private ClienteJPA_ItfRep clientes;
    private ProdutoJPA_ItfRep produtos;

    public PedidosRepositoryJPA(PedidoJPA_ItfRep pedidos, HistoricoStatusJPA_ItfRep historicos,
            ClienteJPA_ItfRep clientes, ProdutoJPA_ItfRep produtos) {
        this.pedidos = pedidos;
        this.historicos = historicos;
        this.clientes = clientes;
        this.produtos = produtos;
    }

    /* UC6: Converte o pedido para PedidoJPA, salva (o banco gera o número e o JPA grava os itens junto), 
    informa o número ao pedido e registra o primeiro status no histórico */

    @Override
    @Transactional // O pedido, os itens e o histórico são gravados juntos ou nenhum é gravado
    public Pedido salva(Pedido pedido) {
        ClienteJPA cliente = clientes.findById(pedido.getCliente().getCpf()).orElseThrow();
        List<ItemPedidoJPA> itens = converteItens(pedido.getItens());

        PedidoJPA salvo = pedidos.save(new PedidoJPA(pedido, cliente, itens)); // O JPA gera os INSERT de pedidos e itensPedido
        pedido.setId(salvo.getId()); // Informa ao pedido o número gerado pelo banco
        registraHistorico(salvo.getId(), pedido.getStatus());
        return pedido;
    }

    // UC7: Busca o pedido pelo número, com cliente e itens, e converte para o domínio (null se não existir)
    @Override
    public Pedido recuperaPorId(long id) {
        return pedidos.findById(id)
            .map(pedido -> pedido.paraDominio())
            .orElse(null);
    }

    // UC8 e UC9: Muda o status do pedido e registra a mudança no histórico
    @Override
    @Transactional // A mudança de status e o registro no histórico acontecem juntos
    public void atualizaStatus(long id, Pedido.Status status) {
        pedidos.findById(id).ifPresent(pedido -> {
            pedido.setStatus(status);
            pedidos.save(pedido);
        });
        registraHistorico(id, status);
    }

    // UC9: Grava a data e hora do pagamento no pedido
    @Override
    @Transactional
    public void registraPagamento(long id, LocalDateTime dataHoraPagamento) {
        pedidos.findById(id).ifPresent(pedido -> {
            pedido.setDataHoraPagamento(dataHoraPagamento);
            pedidos.save(pedido);
        });
    }

    // UC3: Conta os pedidos do cliente desde a data, sem os cancelados, usado pelo desconto de fidelidade
    @Override
    public int contaPedidosDesde(String cpfCliente, LocalDateTime inicio) {
        return (int) pedidos.contaDesde(cpfCliente, inicio, Pedido.Status.CANCELADO); // (int) converte o número longo da contagem
    }

    // UC10: Busca os pedidos do cliente entregues no período e converte cada um para o domínio
    @Override
    public List<Pedido> recuperaEntreguesEntre(String cpfCliente, LocalDateTime inicio, LocalDateTime fim) {
        return pedidos.buscaEntreguesEntre(cpfCliente, Pedido.Status.ENTREGUE, inicio, fim).stream()
            .map(pedido -> pedido.paraDominio())
            .toList();
    }

    // Converte cada ItemPedido do domínio em ItemPedidoJPA, buscando o ProdutoJPA correspondente
    private List<ItemPedidoJPA> converteItens(List<ItemPedido> itens) {
        return itens.stream()
            .map(item -> new ItemPedidoJPA(
                produtos.findById(item.getItem().getId()).orElseThrow(),
                item.getQuantidade()
            ))
            .toList();
    }

    // Grava no histórico o status do pedido com a data e hora atual
    private void registraHistorico(long idPedido, Pedido.Status status) {
        historicos.save(new HistoricoStatusJPA(idPedido, status, LocalDateTime.now()));
    }
}