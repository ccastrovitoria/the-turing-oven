package com.turingoven.Aplicacao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.turingoven.Aplicacao.Requests.CadastrarClienteRequest;
import com.turingoven.Aplicacao.Responses.CadastroClienteResponse;
import com.turingoven.Dominio.Entidades.Cliente;
import com.turingoven.Dominio.Servicos.ClienteService;

/* UC11: NEW — Caso de uso Cadastrar um usuário, entrega os dados recebidos ao ClienteService 
e devolve o cliente cadastrado em um CadastroClienteResponse */

@Component // Anotação para indicar que esta classe é um componente gerenciado pelo Spring
public class CadastrarClienteUC {
    private ClienteService clienteService;

    @Autowired
    public CadastrarClienteUC(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    // Executa a UC11: cadastra o cliente e devolve os dados salvos
    public CadastroClienteResponse run(CadastrarClienteRequest request) {
        Cliente cliente = clienteService.cadastraCliente(
            request.cpf(),
            request.nome(),
            request.celular(),
            request.endereco(),
            request.email(),
            request.senha()
        );
        return new CadastroClienteResponse(cliente);
    }
}