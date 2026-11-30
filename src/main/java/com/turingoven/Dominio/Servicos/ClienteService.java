package com.turingoven.Dominio.Servicos;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.turingoven.Dominio.Dados.ClientesRepository;
import com.turingoven.Dominio.Entidades.Cliente;


/* UC11: NEW — Confere os dados do cadastro, impede CPF ou e-mail repetidos e criptografa a senha 
antes de pedir ao ClientesRepository para salvar o cliente (a UC12 vai usar esta classe para conferir a senha)
UC12: Adicionado autenticaCliente, que confere o e-mail e a senha de quem quer entrar no sistema */

@Service // Informa ao Spring que essa classe representa um serviço e deve ser gerenciada por ele
public class ClienteService {
    private static final int TAMANHO_MINIMO_SENHA = 6;

    private ClientesRepository clientesRepository;
    private BCryptPasswordEncoder criptografiaSenha; // Transforma a senha em um código que não dá para desfazer

    @Autowired
    public ClienteService(ClientesRepository clientesRepository) {
        this.clientesRepository = clientesRepository;
        this.criptografiaSenha = new BCryptPasswordEncoder();
    }

    // Cadastra o cliente se os dados estiverem certos e devolve o Cliente salvo (sem a senha)
    public Cliente cadastraCliente(String cpf, String nome, String celular, String endereco, String email, String senha) {
        exigeCampo(cpf, "CPF");
        exigeCampo(nome, "nome");
        exigeCampo(celular, "celular");
        exigeCampo(endereco, "endereço");
        exigeCampo(email, "e-mail");
        exigeCampo(senha, "senha");

        String emailPadronizado = email.trim().toLowerCase(); // "Ana@Email.com " → "ana@email.com", assim o login não depende de maiúsculas
        if (!emailPadronizado.contains("@")) {
            throw new IllegalArgumentException("E-mail inválido: " + email);
        }
        if (senha.length() < TAMANHO_MINIMO_SENHA) {
            throw new IllegalArgumentException("A senha precisa ter pelo menos " + TAMANHO_MINIMO_SENHA + " caracteres");
        }
        if (clientesRepository.recuperaPorCpf(cpf.trim()) != null) {
            throw new IllegalStateException("Já existe um cliente cadastrado com o CPF: " + cpf);
        }
        if (clientesRepository.recuperaPorEmail(emailPadronizado) != null) {
            throw new IllegalStateException("Já existe um cliente cadastrado com o e-mail: " + emailPadronizado);
        }

        Cliente cliente = new Cliente(cpf.trim(), nome.trim(), celular.trim(), endereco.trim(), emailPadronizado);
        String senhaCriptografada = criptografiaSenha.encode(senha); // A senha original nunca vai para o banco
        clientesRepository.cadastra(cliente, senhaCriptografada);
        return cliente;
    }

        /* Confere se o e-mail existe e se a senha bate com a criptografada guardada no banco, 
    a mensagem de erro é a mesma nos dois casos para não revelar quais e-mails estão cadastrados */

    public Cliente autenticaCliente(String email, String senha) {
        exigeCampo(email, "e-mail");
        exigeCampo(senha, "senha");

        String emailPadronizado = email.trim().toLowerCase(); // Mesmo padrão usado no cadastro, assim "Ana@Email.com" encontra "ana@email.com"
        Cliente cliente = clientesRepository.recuperaPorEmail(emailPadronizado);
        String senhaCriptografada = clientesRepository.recuperaSenhaPorEmail(emailPadronizado);

        // matches criptografa a senha digitada do mesmo jeito e compara com a guardada (a guardada nunca é desfeita)
        if (cliente == null || senhaCriptografada == null || !criptografiaSenha.matches(senha, senhaCriptografada)) {
            throw new SecurityException("E-mail ou senha inválidos");
        }
        return cliente;
    }

    // Gera erro se o campo não foi enviado ou veio só com espaços
    private void exigeCampo(String valor, String nomeCampo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("O campo " + nomeCampo + " é obrigatório");
        }
    }
}