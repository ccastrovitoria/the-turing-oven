package com.turingoven.Dominio.Servicos;

import org.springframework.stereotype.Component;

/* UC6: NEW — Imposto progressivo: 10% até R$ 100,00 e 15% sobre o valor que passar disso */

@Component // Indica que esta classe é um componente gerenciado pelo Spring
public class ImpostoProgressivoLei10002 implements CalculoImposto {
    private static final double LIMITE = 10000; // R$ 100,00 em centavos

    @Override
    public String lei() {
        return "10002";
    }

    @Override
    public double calcula(double valorItens) {
        if (valorItens <= LIMITE) {
            return valorItens * 0.10;
        }
        double excedente = valorItens - LIMITE; // Parte do valor que passou de R$ 100,00
        return LIMITE * 0.10 + excedente * 0.15;
    }
}