
package com.turingoven.Dominio.Servicos;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.springframework.stereotype.Service;

@Service
public class PoliticasDescontoService {

    // Lista com todas as estratégias de desconto disponíveis.
    private final List<PoliticaDesconto> politicas;

    // Armazena a política que está selecionada no momento.
    // AtomicReference permite atualizar a referência com segurança
    // enquanto a aplicação está em execução.
    private final AtomicReference<PoliticaDesconto> politicaCorrente;

    public PoliticasDescontoService(List<PoliticaDesconto> politicas) {

        // O Spring injeta todas as classes que implementam
        // a interface PoliticaDesconto.
        this.politicas = List.copyOf(politicas);

        // É necessário existir pelo menos uma política cadastrada.
        if (this.politicas.isEmpty()) {
            throw new IllegalStateException(
                "Nenhuma política de desconto foi cadastrada."
            );
        }

        // Define a primeira política cadastrada como padrão inicial.
        // O administrador poderá alterá-la posteriormente.
        this.politicaCorrente = new AtomicReference<>(this.politicas.get(0));
    }

    // Retorna todas as políticas disponíveis (UC3).
    public List<PoliticaDesconto> listarPoliticasDisponiveis() {
        return politicas;
    }

    // Localiza uma política pelo seu código.
    public PoliticaDesconto buscarPorCodigo(String codigo) {

        return politicas.stream()
            .filter(politica -> politica.codigo().equals(codigo))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException(
                "Política de desconto não cadastrada: " + codigo
            ));
    }

    // Altera a política corrente (UC4).
    public PoliticaDesconto definirPoliticaCorrente(String codigo) {

        // Primeiro valida se o código existe.
        PoliticaDesconto politica = buscarPorCodigo(codigo);

        // Atualiza a política corrente imediatamente.
        politicaCorrente.set(politica);

        return politica;
    }

    // Permite que outros componentes consultem a política corrente.
    public PoliticaDesconto obterPoliticaCorrente() {
        return politicaCorrente.get();
    }
}
