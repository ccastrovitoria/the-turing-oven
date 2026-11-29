package com.turingoven.Adaptadores.Apresentacao;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.turingoven.Adaptadores.Apresentacao.Presenters.PedidoPresenter;
import com.turingoven.Aplicacao.SubmeterPedidoUC;
import com.turingoven.Aplicacao.Requests.SubmeterPedidoRequest;
import com.turingoven.Aplicacao.Responses.SubmeterPedidoResponse;
import com.turingoven.Dominio.Entidades.Pedido;

/* UC6: NEW — Recebe as requisições HTTP relacionadas aos pedidos e encaminha ao caso de uso apropriado 
(UC7, UC8 e UC9 vão adicionar novos endpoints aqui) */

@RestController
@RequestMapping("/pedido")
public class PedidoController {
    private final SubmeterPedidoUC submeterPedidoUC;

    public PedidoController(SubmeterPedidoUC submeterPedidoUC) {
        this.submeterPedidoUC = submeterPedidoUC;
    }

    /* @PostMapping indica que, quando alguém fizer uma requisição POST para /pedido, este método será executado
    POST é o tipo de requisição HTTP usado para enviar dados ao servidor, aqui os dados do pedido */

    @PostMapping
    @CrossOrigin("*") // Permite que qualquer origem (domínio) faça requisições para este endpoint
    public PedidoPresenter submeterPedido(@RequestBody SubmeterPedidoRequest request) { // @RequestBody transforma o JSON recebido em um SubmeterPedidoRequest
        SubmeterPedidoResponse response = submeterPedidoUC.run(request);
        return montaPresenter(response);
    }

    // Transforma o resultado do caso de uso no formato que será devolvido em JSON
    private PedidoPresenter montaPresenter(SubmeterPedidoResponse response) {
        Pedido pedido = response.getPedido();
        List<String> itensIndisponiveis = response.getItensIndisponiveis().stream()
            .map(produto -> produto.getDescricao()) // Pega só a descrição de cada produto sem estoque
            .toList();

        return new PedidoPresenter(
            response.isAprovado(),
            pedido.getId(),
            pedido.getStatus().name(),
            pedido.getEnderecoEntrega(),
            pedido.getValor(),
            pedido.getDesconto(),
            pedido.getImpostos(),
            pedido.getValorCobrado(),
            itensIndisponiveis
        );
    }

    /* Quando o PedidoService gera um IllegalArgumentException (cliente ou produto não encontrado, quantidade 
    inválida), devolve o erro 400 com a mensagem, em vez de um erro genérico 500 */

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String trataErroDoPedido(IllegalArgumentException erro) {
        return erro.getMessage();
    }
}