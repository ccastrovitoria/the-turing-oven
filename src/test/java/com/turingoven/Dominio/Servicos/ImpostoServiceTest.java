package com.turingoven.Dominio.Servicos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

/* UC6: NEW — Testes unitários do ImpostoService, criando o serviço direto com as leis disponíveis, sem 
iniciar o Spring nem o banco de dados (valores em centavos)

Casos de teste:
CT1 — Lei 10001 com R$ 150,00 → imposto de R$ 15,00 (10%)
CT2 — Lei 10002 com R$ 150,00 → imposto de R$ 17,50 (10% de R$ 100,00 + 15% de R$ 50,00)
CT3 — Lei 10002 com R$ 80,00, abaixo do limite → imposto de R$ 8,00 (só 10%)
CT4 — Lei 10002 com exatamente R$ 100,00 → imposto de R$ 10,00 (o limite ainda usa 10%)
CT5 — Pedido com valor zero → imposto zero
CT6 — Lei que não existe → erro ao criar o serviço */

class ImpostoServiceTest {

    // Monta o serviço com as duas leis, escolhendo qual usar, como o Spring faria com a variável IMPOSTO_LEI
    private ImpostoService criaServico(String lei) {
        List<CalculoImposto> leis = List.of(new ImpostoUnicoLei10001(), new ImpostoProgressivoLei10002());
        return new ImpostoService(leis, lei);
    }

    @Test // CT1
    void lei10001CalculaDezPorCento() {
        ImpostoService servico = criaServico("10001");
        assertEquals(1500.0, servico.calculaImposto(15000), 0.001); // 0.001 é a margem aceita para números com vírgula
    }

    @Test // CT2
    void lei10002CalculaQuinzePorCentoSobreOExcedente() {
        ImpostoService servico = criaServico("10002");
        assertEquals(1750.0, servico.calculaImposto(15000), 0.001);
    }

    @Test // CT3
    void lei10002AbaixoDoLimiteCalculaDezPorCento() {
        ImpostoService servico = criaServico("10002");
        assertEquals(800.0, servico.calculaImposto(8000), 0.001);
    }

    @Test // CT4
    void lei10002NoLimiteCalculaDezPorCento() {
        ImpostoService servico = criaServico("10002");
        assertEquals(1000.0, servico.calculaImposto(10000), 0.001);
    }

    @Test // CT5
    void valorZeroNaoGeraImposto() {
        ImpostoService servico = criaServico("10001");
        assertEquals(0.0, servico.calculaImposto(0), 0.001);
    }

    @Test // CT6
    void leiInexistenteGeraErro() {
        assertThrows(IllegalStateException.class, () -> criaServico("99999")); // Confere se o serviço recusa uma lei desconhecida
    }
}