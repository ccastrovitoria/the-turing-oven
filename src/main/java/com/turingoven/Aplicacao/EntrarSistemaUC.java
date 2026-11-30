package com.turingoven.Aplicacao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.turingoven.Aplicacao.Requests.EntrarSistemaRequest;
import com.turingoven.Aplicacao.Responses.EntrarSistemaResponse;
import com.turingoven.Dominio.Entidades.Cliente;
import com.turingoven.Dominio.Servicos.ClienteService;

/* UC12: NEW — Caso de uso Entrar no sistema, pede ao ClienteService para conferir o e-mail e a senha 
e devolve o cliente autenticado em um EntrarSistemaResponse */

@Component // Anotação para indicar que esta classe é um componente gerenciado pelo Spring
public class EntrarSistemaUC {
    private ClienteService clienteService;

    @Autowired // O Spring cria esta classe usando este construtor e entrega o ClienteService pronto
    public EntrarSistemaUC(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    // Executa a UC12: confere as credenciais e devolve os dados do cliente
    public EntrarSistemaResponse run(EntrarSistemaRequest request) {
        Cliente cliente = clienteService.autenticaCliente(request.email(), request.senha());
        return new EntrarSistemaResponse(cliente);
    }
}