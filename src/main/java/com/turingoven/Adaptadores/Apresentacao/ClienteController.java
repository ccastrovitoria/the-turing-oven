package com.turingoven.Adaptadores.Apresentacao;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.turingoven.Adaptadores.Apresentacao.Presenters.ClientePresenter;
import com.turingoven.Aplicacao.CadastrarClienteUC;
import com.turingoven.Aplicacao.Requests.CadastrarClienteRequest;
import com.turingoven.Aplicacao.Responses.CadastroClienteResponse;
import com.turingoven.Dominio.Entidades.Cliente;

/* UC11: NEW — Recebe as requisições HTTP relacionadas aos clientes e encaminha ao caso de uso apropriado 
(a UC12 vai adicionar o endpoint de entrar no sistema aqui) */

@RestController
@RequestMapping("/cliente")
public class ClienteController {
    private final CadastrarClienteUC cadastrarClienteUC;

    public ClienteController(CadastrarClienteUC cadastrarClienteUC) {
        this.cadastrarClienteUC = cadastrarClienteUC;
    }

    /* @PostMapping indica que, quando alguém fizer uma requisição POST para /cliente, este método será executado 
    @ResponseStatus(CREATED) devolve o código 201, que significa "criado com sucesso" */

    @PostMapping
    @CrossOrigin("*") // Permite que qualquer origem (domínio) faça requisições para este endpoint
    @ResponseStatus(HttpStatus.CREATED)
    public ClientePresenter cadastrarCliente(@RequestBody CadastrarClienteRequest request) { // @RequestBody transforma o JSON recebido em um CadastrarClienteRequest
        CadastroClienteResponse response = cadastrarClienteUC.run(request);
        Cliente cliente = response.cliente();
        return new ClientePresenter(cliente.getCpf(), cliente.getNome(), cliente.getCelular(), cliente.getEndereco(), cliente.getEmail());
    }

    /* Quando o ClienteService gera um IllegalArgumentException (campo faltando ou inválido) ou um 
    IllegalStateException (CPF ou e-mail já cadastrado), devolve o erro 400 com a mensagem, em vez de um erro genérico 500 */

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String trataErroDoCadastro(RuntimeException erro) {
        return erro.getMessage();
    }
}