package com.turingoven.Dominio.Servicos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.turingoven.Dominio.Dados.ClientesRepository;
import com.turingoven.Dominio.Entidades.Cliente;
import com.turingoven.Dominio.Entidades.Usuario;

/* UC12: NEW — Testes unitários do AutenticacaoService, criando o serviço direto com um ClientesRepository
de mentira guardado na memória, sem iniciar o Spring nem o banco de dados

Casos de teste:
CT1 — Cliente cadastrado entra com e-mail e senha certos → recebe token com perfil CLIENTE e o CPF dele
CT2 — Cliente com a senha errada → erro
CT3 — Administrador das variáveis de ambiente entra → recebe token com perfil ADMINISTRADOR
CT4 — Sem administrador configurado, o e-mail e a senha de administrador não funcionam → erro
CT5 — Token que não existe → erro
CT6 — Sem token → erro
CT7 — Cada entrada no sistema gera um token diferente */

class AutenticacaoServiceTest {
    private static final String EMAIL_CLIENTE = "ana@email.com";
    private static final String SENHA_CLIENTE = "senha123";
    private static final String EMAIL_ADMIN = "admin@turingoven.com";
    private static final String SENHA_ADMIN = "admin123";

    // ClientesRepository de mentira: guarda os clientes e as senhas criptografadas em mapas na memória
    private static class ClientesRepositoryMemoria implements ClientesRepository {
        private final Map<String, Cliente> clientesPorEmail = new HashMap<>();
        private final Map<String, String> senhasPorEmail = new HashMap<>();

        @Override
        public Cliente recuperaPorCpf(String cpf) {
            return clientesPorEmail.values().stream()
                .filter(cliente -> cliente.getCpf().equals(cpf))
                .findFirst()
                .orElse(null);
        }

        @Override
        public Cliente recuperaPorEmail(String email) {
            return clientesPorEmail.get(email);
        }

        @Override
        public void cadastra(Cliente cliente, String senhaCriptografada) {
            clientesPorEmail.put(cliente.getEmail(), cliente);
            senhasPorEmail.put(cliente.getEmail(), senhaCriptografada);
        }

        @Override
        public String recuperaSenhaPorEmail(String email) {
            return senhasPorEmail.get(email);
        }
    }

    // Monta o serviço com um cliente já cadastrado e o administrador informado, como o Spring faria com ADMIN_EMAIL e ADMIN_SENHA
    private AutenticacaoService criaServico(String emailAdmin, String senhaAdmin) {
        ClienteService clienteService = new ClienteService(new ClientesRepositoryMemoria());
        clienteService.cadastraCliente("9003", "Ana", "51999999999", "Rua Teste, 1", EMAIL_CLIENTE, SENHA_CLIENTE);
        return new AutenticacaoService(clienteService, emailAdmin, senhaAdmin);
    }

    @Test // CT1
    void clienteEntraComPerfilCliente() {
        AutenticacaoService servico = criaServico(EMAIL_ADMIN, SENHA_ADMIN);
        Usuario usuario = servico.recuperaUsuario(servico.entra(EMAIL_CLIENTE, SENHA_CLIENTE));
        assertEquals(Usuario.Perfil.CLIENTE, usuario.perfil());
        assertEquals("9003", usuario.cpf());
    }

    @Test // CT2
    void clienteComSenhaErradaGeraErro() {
        AutenticacaoService servico = criaServico(EMAIL_ADMIN, SENHA_ADMIN);
        assertThrows(SecurityException.class, () -> servico.entra(EMAIL_CLIENTE, "senhaErrada"));
    }

    @Test // CT3
    void administradorEntraComPerfilAdministrador() {
        AutenticacaoService servico = criaServico(EMAIL_ADMIN, SENHA_ADMIN);
        Usuario usuario = servico.recuperaUsuario(servico.entra(EMAIL_ADMIN, SENHA_ADMIN));
        assertEquals(Usuario.Perfil.ADMINISTRADOR, usuario.perfil());
    }

    @Test // CT4
    void semAdministradorConfiguradoNinguemEntraComoAdministrador() {
        AutenticacaoService servico = criaServico("", ""); // Como se ADMIN_EMAIL e ADMIN_SENHA não existissem
        assertThrows(SecurityException.class, () -> servico.entra(EMAIL_ADMIN, SENHA_ADMIN));
    }

    @Test // CT5
    void tokenInexistenteGeraErro() {
        AutenticacaoService servico = criaServico(EMAIL_ADMIN, SENHA_ADMIN);
        assertThrows(SecurityException.class, () -> servico.recuperaUsuario("token-que-nao-existe"));
    }

    @Test // CT6
    void semTokenGeraErro() {
        AutenticacaoService servico = criaServico(EMAIL_ADMIN, SENHA_ADMIN);
        assertThrows(SecurityException.class, () -> servico.recuperaUsuario(null));
    }

    @Test // CT7
    void cadaEntradaGeraUmTokenDiferente() {
        AutenticacaoService servico = criaServico(EMAIL_ADMIN, SENHA_ADMIN);
        assertNotEquals(servico.entra(EMAIL_CLIENTE, SENHA_CLIENTE), servico.entra(EMAIL_CLIENTE, SENHA_CLIENTE));
    }
}
