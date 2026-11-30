package com.turingoven.Aplicacao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.turingoven.Aplicacao.Requests.EntrarSistemaRequest;
import com.turingoven.Aplicacao.Responses.EntrarSistemaResponse;
import com.turingoven.Dominio.Entidades.Usuario;
import com.turingoven.Dominio.Servicos.AutenticacaoService;

/* UC12: NEW — Caso de uso Entrar no sistema, pede ao AutenticacaoService para conferir o e-mail e a senha
e devolve o token e o usuário que entrou em um EntrarSistemaResponse

O AutenticacaoService passou a conferir o administrador e os clientes e a gerar o token
ClienteService clienteService → substituido → AutenticacaoService autenticacaoService
clienteService.autenticaCliente(...) → substituido → autenticacaoService.entra(...) */

@Component // Anotação para indicar que esta classe é um componente gerenciado pelo Spring
public class EntrarSistemaUC {
    private AutenticacaoService autenticacaoService;

    @Autowired // O Spring cria esta classe usando este construtor e entrega o AutenticacaoService pronto
    public EntrarSistemaUC(AutenticacaoService autenticacaoService) {
        this.autenticacaoService = autenticacaoService;
    }

    // Executa a UC12: confere as credenciais e devolve o token e quem entrou
    public EntrarSistemaResponse run(EntrarSistemaRequest request) {
        String token = autenticacaoService.entra(request.email(), request.senha());
        Usuario usuario = autenticacaoService.recuperaUsuario(token);
        return new EntrarSistemaResponse(token, usuario);
    }
}
