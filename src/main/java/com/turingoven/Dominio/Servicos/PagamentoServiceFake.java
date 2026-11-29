package com.turingoven.Dominio.Servicos;

import org.springframework.stereotype.Service;

import com.turingoven.Dominio.Entidades.Pedido;

/* UC9: NEW — Pagamento simulado que sempre aprova, como o enunciado permite ("um fake que responde sempre 
que o pagamento foi efetuado") */

@Service // Informa ao Spring que essa classe representa um serviço e deve ser gerenciada por ele
public class PagamentoServiceFake implements IPagamentoService {

    @Override
    public boolean efetuaPagamento(Pedido pedido) {
        System.out.println("Pagamento simulado aprovado para o pedido " + pedido.getId());
        return true;
    }
}