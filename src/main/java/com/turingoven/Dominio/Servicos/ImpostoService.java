package com.turingoven.Dominio.Servicos;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/* UC6: NEW — Escolhe a forma de cálculo de imposto pela variável de ambiente IMPOSTO_LEI e 
calcula o imposto dos pedidos com ela */

@Service // Informa ao Spring que essa classe representa um serviço e deve ser gerenciada por ele
public class ImpostoService {
    private final CalculoImposto calculoImposto;

    /* O Spring entrega todas as classes que implementam CalculoImposto e o valor da variável IMPOSTO_LEI 
    (se ela não existir, usa "10001") */

    public ImpostoService(List<CalculoImposto> calculos, @Value("${IMPOSTO_LEI:10001}") String lei) {
        this.calculoImposto = escolheCalculo(calculos, lei);
    }

    // Calcula o imposto sobre a soma dos itens usando a lei escolhida
    public double calculaImposto(double valorItens) {
        return calculoImposto.calcula(valorItens);
    }

    // Procura na lista a forma de cálculo que corresponde à lei informada
    private CalculoImposto escolheCalculo(List<CalculoImposto> calculos, String lei) {
        for (CalculoImposto calculo : calculos) {
            if (calculo.lei().equals(lei)) {
                return calculo;
            }
        }
        throw new IllegalStateException("Nenhum cálculo de imposto cadastrado para a lei: " + lei);
    }
}