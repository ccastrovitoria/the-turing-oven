package com.turingoven.Dominio.Servicos;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.springframework.stereotype.Service;

@Service
public class PoliticasDescontoService {

    // Lista com todas as estratégias de desconto disponíveis
    private final List<PoliticaDesconto> politicas;

    // Armazena a política selecionada atualmente
    private final AtomicReference<PoliticaDesconto> politicaAtual;

    public PoliticasDescontoService(List<PoliticaDesconto> politicas) {

        // O Spring injeta todas as classes que implementam a interface PoliticaDesconto
        this.politicas = List.copyOf(politicas);

        if (this.politicas.isEmpty()) {
            throw new IllegalStateException(
                "Nenhuma política de desconto foi cadastrada."
            );
        }

        // Define a primeira política cadastrada como padrão inicial
        this.politicaAtual = new AtomicReference<>(this.politicas.get(0));
    }

    // Retorna todas as políticas disponíveis (UC3)
    public List<PoliticaDesconto> listarPoliticasDisponiveis() {
        return politicas;
    }

    // Localiza uma política pelo seu código
    public PoliticaDesconto buscarPorCodigo(String codigo) {

        return politicas.stream()
            .filter(politica -> politica.codigo().equals(codigo))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException(
                "Política de desconto não cadastrada: " + codigo
            ));
    }

    // Altera a política atual (UC4)
    public PoliticaDesconto definirPoliticaAtual(String codigo) {

        PoliticaDesconto politica = buscarPorCodigo(codigo);
        politicaAtual.set(politica);

        return politica;
    }

    // Permite consultar qual política está selecionada atualmente
    public PoliticaDesconto obterPoliticaAtual() {
        return politicaAtual.get();
    }
}
