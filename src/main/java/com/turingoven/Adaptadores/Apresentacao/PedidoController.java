package com.turingoven.Adaptadores.Apresentacao;

import java.util.List;
import java.time.LocalDate;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.format.annotation.DateTimeFormat;

import com.turingoven.Adaptadores.Apresentacao.Presenters.PedidoPresenter;
import com.turingoven.Adaptadores.Apresentacao.Presenters.StatusPedidoPresenter;
import com.turingoven.Adaptadores.Apresentacao.Presenters.PagamentoPresenter;
import com.turingoven.Adaptadores.Apresentacao.Presenters.PedidoEntreguePresenter;
import com.turingoven.Aplicacao.ListarPedidosEntreguesUC;
import com.turingoven.Aplicacao.Responses.PedidosEntreguesResponse;
import com.turingoven.Aplicacao.PagarPedidoUC;
import com.turingoven.Aplicacao.CancelarPedidoUC;
import com.turingoven.Aplicacao.SolicitarStatusPedidoUC;
import com.turingoven.Aplicacao.SubmeterPedidoUC;
import com.turingoven.Aplicacao.Requests.SubmeterPedidoRequest;
import com.turingoven.Aplicacao.Responses.StatusPedidoResponse;
import com.turingoven.Aplicacao.Responses.SubmeterPedidoResponse;
import com.turingoven.Dominio.Entidades.Pedido;
import com.turingoven.Dominio.Entidades.Usuario;


/* UC6: NEW — Recebe as requisições HTTP relacionadas aos pedidos e encaminha ao caso de uso apropriado 
(UC7, UC8 e UC9 vão adicionar novos endpoints aqui) */

@RestController
@RequestMapping("/pedido")
public class PedidoController {
    private final SubmeterPedidoUC submeterPedidoUC;
    private final SolicitarStatusPedidoUC solicitarStatusPedidoUC;
    private final CancelarPedidoUC cancelarPedidoUC;
    private final PagarPedidoUC pagarPedidoUC;
    private final ListarPedidosEntreguesUC listarPedidosEntreguesUC;

    /* UC7: Adicionados o SolicitarStatusPedidoUC e o endpoint GET /pedido/{numero}/status
    UC8: Adicionados o CancelarPedidoUC, o endpoint PUT /pedido/{numero}/cancelar e o tratamento de IllegalStateException
    UC9: Adicionados o PagarPedidoUC e o endpoint PUT /pedido/{numero}/pagar
    UC10: Adicionados o ListarPedidosEntreguesUC e o endpoint GET /pedido/entregues

    PedidoController(SubmeterPedidoUC submeterPedidoUC) → substituido → 
    PedidoController(SubmeterPedidoUC submeterPedidoUC, SolicitarStatusPedidoUC solicitarStatusPedidoUC, CancelarPedidoUC cancelarPedidoUC, 
    PagarPedidoUC pagarPedidoUC, ListarPedidosEntreguesUC listarPedidosEntreguesUC) */

    /* UC12: Todos os endpoints passaram a receber o cliente que entrou no sistema, guardado na requisição pelo 
    AutenticacaoInterceptor, e usam o CPF dele, adicionado o tratamento de SecurityException (pedido de outro cliente)

    submeterPedido(@RequestBody SubmeterPedidoRequest request) → substituido → 
    submeterPedido(@RequestBody SubmeterPedidoRequest request, @RequestAttribute(...) Usuario usuario)
    listarEntregues(@RequestParam("cpf") String cpf, ...) → substituido → listarEntregues(@RequestAttribute(...) Usuario usuario, ...) */

    public PedidoController(SubmeterPedidoUC submeterPedidoUC, SolicitarStatusPedidoUC solicitarStatusPedidoUC,
            CancelarPedidoUC cancelarPedidoUC, PagarPedidoUC pagarPedidoUC,
            ListarPedidosEntreguesUC listarPedidosEntreguesUC) {
        this.submeterPedidoUC = submeterPedidoUC;
        this.solicitarStatusPedidoUC = solicitarStatusPedidoUC;
        this.cancelarPedidoUC = cancelarPedidoUC;
        this.pagarPedidoUC = pagarPedidoUC;
        this.listarPedidosEntreguesUC = listarPedidosEntreguesUC;
    }

    /* @PostMapping indica que, quando alguém fizer uma requisição POST para /pedido, este método será executado
    POST é o tipo de requisição HTTP usado para enviar dados ao servidor, aqui os dados do pedido */

    @PostMapping
    @CrossOrigin("*") // Permite que qualquer origem (domínio) faça requisições para este endpoint
    public PedidoPresenter submeterPedido(@RequestBody SubmeterPedidoRequest request, // @RequestBody transforma o JSON recebido em um SubmeterPedidoRequest
            @RequestAttribute(AutenticacaoInterceptor.ATRIBUTO_USUARIO) Usuario usuario) { // @RequestAttribute pega o usuário guardado pelo AutenticacaoInterceptor
        SubmeterPedidoResponse response = submeterPedidoUC.run(usuario.cpf(), request);
        return montaPresenter(response);
    }

    /* @GetMapping("/{numero}/status") indica que, quando alguém fizer uma requisição GET para 
    /pedido/{numero}/status, este método será executado */

    @GetMapping("/{numero}/status")
    @CrossOrigin("*")
    public StatusPedidoPresenter solicitarStatus(@PathVariable("numero") long numero, // PathVariable pega o número informado na URL
            @RequestAttribute(AutenticacaoInterceptor.ATRIBUTO_USUARIO) Usuario usuario) {
        StatusPedidoResponse response = solicitarStatusPedidoUC.run(numero, usuario.cpf());
        return new StatusPedidoPresenter(response.numero(), response.status().name());
    }

    /* @PutMapping("/{numero}/cancelar") indica que, quando alguém fizer uma requisição PUT para 
    /pedido/{numero}/cancelar, este método será executado (PUT porque altera o status de um pedido que já existe) */

    @PutMapping("/{numero}/cancelar")
    @CrossOrigin("*")
    public StatusPedidoPresenter cancelarPedido(@PathVariable("numero") long numero,
            @RequestAttribute(AutenticacaoInterceptor.ATRIBUTO_USUARIO) Usuario usuario) {
        StatusPedidoResponse response = cancelarPedidoUC.run(numero, usuario.cpf());
        return new StatusPedidoPresenter(response.numero(), response.status().name());
    }

    /* @PutMapping("/{numero}/pagar") indica que, quando alguém fizer uma requisição PUT para 
    /pedido/{numero}/pagar, este método será executado */

    @PutMapping("/{numero}/pagar")
    @CrossOrigin("*")
    public PagamentoPresenter pagarPedido(@PathVariable("numero") long numero,
            @RequestAttribute(AutenticacaoInterceptor.ATRIBUTO_USUARIO) Usuario usuario) {
        StatusPedidoResponse response = pagarPedidoUC.run(numero, usuario.cpf());
        String mensagem = "Pagamento confirmado, o pedido número " + response.numero() + " foi enviado para a cozinha";
        return new PagamentoPresenter(response.numero(), response.status().name(), mensagem);
    }

    /* @GetMapping("/entregues") indica que, quando alguém fizer uma requisição GET para 
    /pedido/entregues?inicio=AAAA-MM-DD&fim=AAAA-MM-DD, este método será executado 
    (o CPF vem do cliente que entrou no sistema) */

    @GetMapping("/entregues")
    @CrossOrigin("*")
    public List<PedidoEntreguePresenter> listarEntregues(
            @RequestAttribute(AutenticacaoInterceptor.ATRIBUTO_USUARIO) Usuario usuario,
            @RequestParam("inicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio, // Converte "2026-11-29" em data
            @RequestParam("fim") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        PedidosEntreguesResponse response = listarPedidosEntreguesUC.run(usuario.cpf(), inicio, fim);
        return response.pedidos().stream()
            .map(pedido -> new PedidoEntreguePresenter(
                pedido.getId(),
                pedido.getEnderecoEntrega(),
                pedido.getDataHoraCriacao(),
                pedido.getDataHoraPagamento(),
                pedido.getValorCobrado()
            )) // Transforma cada Pedido em um PedidoEntreguePresenter
            .toList();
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

    /* Quando o PedidoService gera um IllegalArgumentException (cliente, produto ou pedido não encontrado, 
    quantidade inválida) ou um IllegalStateException (pedido que não pode ser cancelado), devolve o erro 400 
    com a mensagem, em vez de um erro genérico 500 */

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String trataErroDoPedido(RuntimeException erro) {
        return erro.getMessage();
    }

    // Quando o pedido é de outro cliente, devolve o erro 403 (proibido) com a mensagem
    @ExceptionHandler(SecurityException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String trataPedidoDeOutroCliente(SecurityException erro) {
        return erro.getMessage();
    }
}