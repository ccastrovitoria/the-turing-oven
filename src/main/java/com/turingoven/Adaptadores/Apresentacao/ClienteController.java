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
import com.turingoven.Adaptadores.Apresentacao.Presenters.EntrarSistemaPresenter;
import com.turingoven.Aplicacao.CadastrarClienteUC;
import com.turingoven.Aplicacao.EntrarSistemaUC;
import com.turingoven.Aplicacao.Requests.CadastrarClienteRequest;
import com.turingoven.Aplicacao.Requests.EntrarSistemaRequest;
import com.turingoven.Aplicacao.Responses.CadastroClienteResponse;
import com.turingoven.Aplicacao.Responses.EntrarSistemaResponse;
import com.turingoven.Dominio.Entidades.Cliente;

// UC11: NEW — Recebe as requisições HTTP relacionadas aos clientes e encaminha ao caso de uso apropriado

@RestController
@RequestMapping("/cliente")
public class ClienteController {
    private final CadastrarClienteUC cadastrarClienteUC;
    private final EntrarSistemaUC entrarSistemaUC;

    /* UC12: Adicionados o EntrarSistemaUC, o endpoint POST /cliente/entrar e o tratamento de SecurityException,
    o entrarSistema devolve o token que o cliente ou o administrador envia nas próximas requisições

    ClienteController(CadastrarClienteUC cadastrarClienteUC) → substituido → 
    ClienteController(CadastrarClienteUC cadastrarClienteUC, EntrarSistemaUC entrarSistemaUC)

    ClientePresenter entrarSistema(...) → substituido → EntrarSistemaPresenter entrarSistema(...) */

    public ClienteController(CadastrarClienteUC cadastrarClienteUC, EntrarSistemaUC entrarSistemaUC) {
        this.cadastrarClienteUC = cadastrarClienteUC;
        this.entrarSistemaUC = entrarSistemaUC;
    }

    /* @PostMapping indica que, quando alguém fizer uma requisição POST para /cliente, este método será executado 
    @ResponseStatus(CREATED) devolve o código 201, que significa "criado com sucesso" */

    @PostMapping
    @CrossOrigin("*") // Permite que qualquer origem (domínio) faça requisições para este endpoint
    @ResponseStatus(HttpStatus.CREATED)
    public ClientePresenter cadastrarCliente(@RequestBody CadastrarClienteRequest request) { // @RequestBody transforma o JSON recebido em um CadastrarClienteRequest
        CadastroClienteResponse response = cadastrarClienteUC.run(request);
        return montaPresenter(response.cliente());
    }

    /* @PostMapping("/entrar") indica que, quando alguém fizer uma requisição POST para /cliente/entrar, 
    este método será executado (POST para a senha ir no corpo da requisição e não na URL) */

    @PostMapping("/entrar")
    @CrossOrigin("*")
    public EntrarSistemaPresenter entrarSistema(@RequestBody EntrarSistemaRequest request) { // @RequestBody transforma o JSON recebido em um EntrarSistemaRequest
        EntrarSistemaResponse response = entrarSistemaUC.run(request);
        return new EntrarSistemaPresenter(
            response.token(),
            response.usuario().email(),
            response.usuario().perfil().name()
        );
    }

    // Transforma o Cliente no formato que será devolvido em JSON (a senha nunca é devolvida)
    private ClientePresenter montaPresenter(Cliente cliente) {
        return new ClientePresenter(
            cliente.getCpf(),
            cliente.getNome(),
            cliente.getCelular(),
            cliente.getEndereco(),
            cliente.getEmail()
        );
    }

    /* Quando o ClienteService gera um IllegalArgumentException (campo faltando ou inválido) ou um 
    IllegalStateException (CPF ou e-mail já cadastrado), devolve o erro 400 com a mensagem, em vez de um erro genérico 500 */

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String trataErroDoCadastro(RuntimeException erro) {
        return erro.getMessage();
    }

    // Quando o e-mail ou a senha estão errados, devolve o erro 401 (não autorizado) com a mensagem
    @ExceptionHandler(SecurityException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public String trataErroDeAutenticacao(SecurityException erro) {
        return erro.getMessage();
    }
}