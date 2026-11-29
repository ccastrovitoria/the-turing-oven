package com.turingoven.Dominio.Servicos;

/* UC6: NEW — Toda classe que implementar CalculoImposto precisa informar a lei que representa e 
como calcula o imposto, permitindo trocar a fórmula sem alterar o resto do sistema */

public interface CalculoImposto {

    // Número da lei que identifica esta forma de cálculo
    String lei();

    // Calcula o imposto sobre a soma dos itens do pedido (valores em centavos)
    double calcula(double valorItens);
}