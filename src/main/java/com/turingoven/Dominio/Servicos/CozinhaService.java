package com.turingoven.Dominio.Servicos;

import java.util.Queue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Service;

import com.turingoven.Dominio.Dados.PedidosRepository;
import com.turingoven.Dominio.Entidades.Pedido;

/* UC9: A cozinha passou a ser gerenciada pelo Spring (@Service), a gravar cada mudança de status no banco 
(AGUARDANDO, PREPARACAO e PRONTO) e a enviar o pedido pronto para o EntregaService

CozinhaService() → substituido → CozinhaService(PedidosRepository pedidosRepository, IEntregaService entregaService)
filaSaida.add(emPreparacao) → substituido → entregaService.chegadaDePedido(emPreparacao)
O atributo filaSaida foi removido porque o pedido pronto agora vai direto para o EntregaService */

@Service // Informa ao Spring que essa classe representa um serviço e deve ser gerenciada por ele
public class CozinhaService implements ICozinhaService {
    private Queue<Pedido> filaEntrada;
    private Pedido emPreparacao;
    private PedidosRepository pedidosRepository;
    private IEntregaService entregaService;

    private ScheduledExecutorService scheduler;
    private static final int TEMPO_PREPARO = 20; // Segundos que cada pedido leva para ficar pronto

    public CozinhaService(PedidosRepository pedidosRepository, IEntregaService entregaService) {
        filaEntrada = new LinkedBlockingQueue<Pedido>();
        emPreparacao = null;
        this.pedidosRepository = pedidosRepository;
        this.entregaService = entregaService;
        scheduler = Executors.newSingleThreadScheduledExecutor();
    }

    private synchronized void colocaEmPreparacao(Pedido pedido){
        mudaStatus(pedido, Pedido.Status.PREPARACAO);
        emPreparacao = pedido;
        System.out.println("Pedido em preparacao: "+pedido.getId());
        // Agenda pedidoPronto para ser chamado em 5 segundos
        scheduler.schedule(() -> pedidoPronto(), TEMPO_PREPARO, TimeUnit.SECONDS);
    }

    @Override
    public synchronized void chegadaDePedido(Pedido p) {
        mudaStatus(p, Pedido.Status.AGUARDANDO); // O pedido pago entra na fila da cozinha aguardando preparo
        filaEntrada.add(p);
        System.out.println("Pedido na fila de entrada: "+p.getId());
        if (emPreparacao == null) {
            colocaEmPreparacao(filaEntrada.poll());
        }
    }

    @Override
    public synchronized void pedidoPronto() {
        mudaStatus(emPreparacao, Pedido.Status.PRONTO);
        entregaService.chegadaDePedido(emPreparacao); // Envia o pedido pronto para o setor de entregas
        System.out.println("Pedido enviado para entrega: "+emPreparacao.getId());
        emPreparacao = null;
        // Se tem pedidos na fila, programa a preparação para daqui a 1 segundo
        if (!filaEntrada.isEmpty()){
            Pedido prox = filaEntrada.poll();
            scheduler.schedule(() -> colocaEmPreparacao(prox), 1, TimeUnit.SECONDS);
        }
    }

    // Muda o status do pedido e grava no banco, registrando também no histórico
    private void mudaStatus(Pedido pedido, Pedido.Status status) {
        pedido.setStatus(status);
        pedidosRepository.atualizaStatus(pedido.getId(), status);
    }
}