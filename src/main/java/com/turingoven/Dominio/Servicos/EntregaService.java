package com.turingoven.Dominio.Servicos;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Service;

import com.turingoven.Dominio.Dados.PedidosRepository;
import com.turingoven.Dominio.Entidades.Pedido;

/* UC9: NEW — Entrega simulada: o pedido pronto espera um entregador (TEMPO_ESPERA_ENTREGADOR) até sair para 
entrega (TRANSPORTE) e depois o tempo de transporte (TEMPO_TRANSPORTE) até ser entregue (ENTREGUE), gravando 
cada mudança de status no banco */

@Service // Informa ao Spring que essa classe representa um serviço e deve ser gerenciada por ele
public class EntregaService implements IEntregaService {
    private PedidosRepository pedidosRepository;
    private ScheduledExecutorService scheduler; // Agenda tarefas para acontecerem depois de um tempo
    private static final int TEMPO_ESPERA_ENTREGADOR = 15; // Segundos até um entregador receber o pedido
    private static final int TEMPO_TRANSPORTE = 20; // Segundos do transporte até o cliente

    public EntregaService(PedidosRepository pedidosRepository) {
        this.pedidosRepository = pedidosRepository;
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
    }

    // Recebe o pedido pronto e agenda a saída para entrega daqui a 5 segundos
    @Override
    public void chegadaDePedido(Pedido pedido) {
        System.out.println("Pedido aguardando entregador: " + pedido.getId());
        scheduler.schedule(() -> saiParaEntrega(pedido), 5, TimeUnit.SECONDS);
    }

    // Um entregador recebeu o pedido, agenda a entrega daqui a 5 segundos
    private void saiParaEntrega(Pedido pedido) {
        mudaStatus(pedido, Pedido.Status.TRANSPORTE);
        scheduler.schedule(() -> mudaStatus(pedido, Pedido.Status.ENTREGUE), 5, TimeUnit.SECONDS);
    }

    // Muda o status do pedido e grava no banco, registrando também no histórico
    private void mudaStatus(Pedido pedido, Pedido.Status status) {
        pedido.setStatus(status);
        pedidosRepository.atualizaStatus(pedido.getId(), status);
        System.out.println("Pedido " + pedido.getId() + " agora está " + status);
    }
}