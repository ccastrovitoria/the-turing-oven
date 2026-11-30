package com.turingoven.Adaptadores.Dados;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.turingoven.Dominio.Dados.ClientesRepository;
import com.turingoven.Dominio.Entidades.Cliente;

/* UC6: NEW — Executa no banco de dados as operações exigidas pela interface ClientesRepository, 
consultando os dados dos clientes na tabela clientes */

@Component // Indica que esta classe é um componente gerenciado pelo Spring
public class ClientesRepositoryJDBC implements ClientesRepository {
    private JdbcTemplate jdbcTemplate;

    @Autowired // O Spring cria esta classe usando este construtor e entrega o JdbcTemplate pronto
    public ClientesRepositoryJDBC(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Busca o cliente pelo CPF e transforma a linha do banco em um objeto Cliente
    @Override
    public Cliente recuperaPorCpf(String cpf) {
        String sql = "SELECT cpf, nome, celular, endereco, email FROM clientes WHERE cpf = ?";
        List<Cliente> clientes = this.jdbcTemplate.query(
            sql,
            ps -> ps.setString(1, cpf), // Substitui o ? pelo CPF informado
            (rs, rowNum) -> new Cliente(
                rs.getString("cpf"),
                rs.getString("nome"),
                rs.getString("celular"),
                rs.getString("endereco"),
                rs.getString("email")
            )
        );
        return clientes.isEmpty() ? null : clientes.getFirst(); // Retorna null se nenhum cliente tiver esse CPF
    }

        /* UC11: Adicionados recuperaPorEmail e cadastra, exigidos pela interface ClientesRepository */

    // Busca o cliente pelo e-mail e transforma a linha do banco em um objeto Cliente (a senha não é lida)
    @Override
    public Cliente recuperaPorEmail(String email) {
        String sql = "SELECT cpf, nome, celular, endereco, email FROM clientes WHERE email = ?";
        List<Cliente> clientes = this.jdbcTemplate.query(
            sql,
            ps -> ps.setString(1, email), // Substitui o ? pelo e-mail informado
            (rs, rowNum) -> new Cliente(
                rs.getString("cpf"),
                rs.getString("nome"),
                rs.getString("celular"),
                rs.getString("endereco"),
                rs.getString("email")
            )
        );
        return clientes.isEmpty() ? null : clientes.getFirst(); // Retorna null se nenhum cliente tiver esse e-mail
    }

    // Insere uma nova linha na tabela clientes, cada ? é substituído pelo valor na mesma ordem
    @Override
    public void cadastra(Cliente cliente, String senhaCriptografada) {
        String sql = "INSERT INTO clientes (cpf, nome, celular, endereco, email, senha) VALUES (?, ?, ?, ?, ?, ?)";
        this.jdbcTemplate.update(
            sql,
            cliente.getCpf(),
            cliente.getNome(),
            cliente.getCelular(),
            cliente.getEndereco(),
            cliente.getEmail(),
            senhaCriptografada
        );
    }

        // UC12: Adicionado recuperaSenhaPorEmail, exigido pela interface ClientesRepository

    // Busca só a coluna senha do cliente com esse e-mail
    @Override
    public String recuperaSenhaPorEmail(String email) {
        String sql = "SELECT senha FROM clientes WHERE email = ?";
        List<String> senhas = this.jdbcTemplate.query(
            sql,
            ps -> ps.setString(1, email), // Substitui o ? pelo e-mail informado
            (rs, rowNum) -> rs.getString("senha") // Cada linha vira só o texto da senha criptografada
        );
        return senhas.isEmpty() ? null : senhas.getFirst(); // Retorna null se nenhum cliente tiver esse e-mail
    }
}