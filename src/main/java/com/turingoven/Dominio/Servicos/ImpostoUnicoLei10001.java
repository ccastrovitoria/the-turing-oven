package com.turingoven.Dominio.Servicos;

import org.springframework.stereotype.Component;

/* UC6: NEW — Imposto atual da pizzaria: 10% sobre a soma dos itens */

@Component // Indica que esta classe é um componente gerenciado pelo Spring
public class ImpostoUnicoLei10001 implements CalculoImposto {

    @Override
    public String lei() {
        return "10001";
    }

    @Override
    public double calcula(double valorItens) {
        return valorItens * 0.10;
    }
}