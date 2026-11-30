package com.turingoven.Dominio.Servicos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

/* UC3 e UC4: NEW — Testes unitários do PoliticasDescontoService, criando o serviço direto com as três
políticas, como o Spring faria, sem iniciar o Spring nem o banco de dados

Casos de teste:
CT1 — A lista de políticas disponíveis tem as três políticas (UC3)
CT2 — A política inicial é a Fidelidade mesmo que ela não seja a primeira da lista
CT3 — Definir a PromocaoVerao como atual → a política atual passa a ser a PromocaoVerao (UC4)
CT4 — Código que não existe → erro, e a política atual continua a mesma (UC4)
CT5 — Lista vazia → erro ao criar o serviço */

class PoliticasDescontoServiceTest {

    // Monta o serviço com a Fidelidade por último, para provar que a inicial não depende da ordem
    private PoliticasDescontoService criaServico() {
        List<PoliticaDesconto> politicas = List.of(new PromocaoDiaDosPais(), new PromocaoVerao(), new DescontoFidelidade());
        return new PoliticasDescontoService(politicas);
    }

    @Test // CT1
    void listaTodasAsPoliticasDisponiveis() {
        PoliticasDescontoService servico = criaServico();
        assertEquals(3, servico.listarPoliticasDisponiveis().size());
    }

    @Test // CT2
    void politicaInicialEFidelidade() {
        PoliticasDescontoService servico = criaServico();
        assertEquals("Fidelidade", servico.obterPoliticaAtual().codigo());
    }

    @Test // CT3
    void definePoliticaAtualPeloCodigo() {
        PoliticasDescontoService servico = criaServico();
        servico.definirPoliticaAtual("PromocaoVerao");
        assertEquals("PromocaoVerao", servico.obterPoliticaAtual().codigo());
    }

    @Test // CT4
    void codigoInexistenteGeraErroEMantemPoliticaAtual() {
        PoliticasDescontoService servico = criaServico();
        assertThrows(IllegalArgumentException.class, () -> servico.definirPoliticaAtual("NaoExiste"));
        assertEquals("Fidelidade", servico.obterPoliticaAtual().codigo()); // Confere que o erro não trocou a política
    }

    @Test // CT5
    void listaVaziaGeraErro() {
        assertThrows(IllegalStateException.class, () -> new PoliticasDescontoService(List.of()));
    }
}
