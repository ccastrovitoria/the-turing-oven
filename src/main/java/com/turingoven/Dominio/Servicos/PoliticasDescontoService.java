package com.turingoven.Dominio.Servicos;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.springframework.stereotype.Service;

/* UC3 e UC4: NEW — Guarda todas as políticas de desconto disponíveis (UC3) e qual delas é a atual (UC4),
a política atual pode ser trocada sem reiniciar a aplicação e é usada pelo PedidoService no cálculo dos pedidos */

@Service
public class PoliticasDescontoService {

    // Lista com todas as políticas de desconto disponíveis
    private final List<PoliticaDesconto> politicas;

    // Guarda a política selecionada atualmente
    private final AtomicReference<PoliticaDesconto> politicaAtual;

    public PoliticasDescontoService(List<PoliticaDesconto> politicas) {

        // O Spring entrega todas as classes que implementam a interface PoliticaDesconto
        this.politicas = List.copyOf(politicas);

        if (this.politicas.isEmpty()) {
            throw new IllegalStateException(
                "Nenhuma política de desconto foi cadastrada."
            );
        }

        // Define a DescontoFidelidade como política inicial, sem depender da ordem da lista
        this.politicaAtual = new AtomicReference<>(buscarPorCodigo("Fidelidade"));
    }

    // Retorna todas as políticas disponíveis
    public List<PoliticaDesconto> listarPoliticasDisponiveis() {
        return politicas;
    }

    // Localiza uma política pelo seu código e gera erro se ela não existir
    public PoliticaDesconto buscarPorCodigo(String codigo) {

        return politicas.stream()
            .filter(politica -> politica.codigo().equals(codigo))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException(
                "Política de desconto não cadastrada: " + codigo
            ));
    }

    // Altera a política atual
    public PoliticaDesconto definirPoliticaAtual(String codigo) {

        PoliticaDesconto politica = buscarPorCodigo(codigo);
        politicaAtual.set(politica);

        return politica;
    }

    // Retorna a política selecionada atualmente
    public PoliticaDesconto obterPoliticaAtual() {
        return politicaAtual.get();
    }
}
