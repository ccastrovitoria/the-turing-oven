package com.turingoven.Dominio.Servicos;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.turingoven.Dominio.Entidades.Cliente;
import com.turingoven.Dominio.Entidades.Usuario;

/* UC12: NEW — Confere o e-mail e a senha de quem quer entrar no sistema e entrega um token, um código
aleatório que a pessoa envia nas próximas requisições para dizer quem ela é

O administrador não fica no banco nem no código: o e-mail e a senha dele vêm das variáveis de ambiente
ADMIN_EMAIL e ADMIN_SENHA (se elas não existirem, ninguém entra como administrador)
Os clientes são conferidos pelo ClienteService, com a senha criptografada guardada no banco */

@Service // Informa ao Spring que essa classe representa um serviço e deve ser gerenciada por ele
public class AutenticacaoService {
    private final ClienteService clienteService;
    private final String emailAdministrador;
    private final String senhaAdministrador;

    // Guarda quem está usando cada token (token → usuário), ConcurrentHashMap aguenta várias requisições ao mesmo tempo
    private final Map<String, Usuario> usuariosPorToken = new ConcurrentHashMap<>();

    // O Spring entrega o ClienteService e o valor das variáveis ADMIN_EMAIL e ADMIN_SENHA (vazio se não existirem)
    public AutenticacaoService(ClienteService clienteService,
            @Value("${ADMIN_EMAIL:}") String emailAdministrador,
            @Value("${ADMIN_SENHA:}") String senhaAdministrador) {
        this.clienteService = clienteService;
        this.emailAdministrador = emailAdministrador.trim().toLowerCase();
        this.senhaAdministrador = senhaAdministrador;
    }

    // Confere o e-mail e a senha e devolve um token novo para quem entrou
    public String entra(String email, String senha) {
        Usuario usuario = confereCredenciais(email, senha);
        String token = UUID.randomUUID().toString(); // Código aleatório que não dá para adivinhar
        usuariosPorToken.put(token, usuario);
        return token;
    }

    // Devolve quem é o dono do token e gera erro se o token não foi enviado ou não existe
    public Usuario recuperaUsuario(String token) {
        if (token == null || token.isBlank()) {
            throw new SecurityException("É preciso entrar no sistema e enviar o token no cabeçalho Authorization");
        }
        Usuario usuario = usuariosPorToken.get(token);
        if (usuario == null) {
            throw new SecurityException("Token inválido, entre no sistema novamente");
        }
        return usuario;
    }

    // Primeiro confere se é o administrador, se não for confere como cliente (o ClienteService gera erro se estiver errado)
    private Usuario confereCredenciais(String email, String senha) {
        if (ehAdministrador(email, senha)) {
            return new Usuario(emailAdministrador, null, Usuario.Perfil.ADMINISTRADOR);
        }
        Cliente cliente = clienteService.autenticaCliente(email, senha);
        return new Usuario(cliente.getEmail(), cliente.getCpf(), Usuario.Perfil.CLIENTE);
    }

    // Compara com o administrador das variáveis de ambiente, sem administrador configurado sempre dá falso
    private boolean ehAdministrador(String email, String senha) {
        if (emailAdministrador.isBlank() || senhaAdministrador.isBlank() || email == null || senha == null) {
            return false;
        }
        boolean mesmoEmail = emailAdministrador.equals(email.trim().toLowerCase());
        boolean mesmaSenha = MessageDigest.isEqual( // Compara sem revelar pelo tempo de resposta quantas letras acertou
            senhaAdministrador.getBytes(StandardCharsets.UTF_8),
            senha.getBytes(StandardCharsets.UTF_8)
        );
        return mesmoEmail && mesmaSenha;
    }
}
