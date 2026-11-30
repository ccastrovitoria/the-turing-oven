package com.turingoven.Adaptadores.Dados;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import com.turingoven.Dominio.Entidades.Cliente;

/* JPA: NEW — Representa uma linha da tabela clientes, incluindo a senha criptografada da UC11, que fica só 
aqui e não vai para a entidade Cliente do domínio */

@Entity // Indica ao JPA que esta classe corresponde a uma tabela do banco
@Table(name = "clientes")
public class ClienteJPA {
    @Id // O CPF é a chave primária, informado pelo cliente (não é gerado pelo banco)
    private String cpf;
    private String nome;
    private String celular;
    private String endereco;
    private String email;
    private String senha; // Senha criptografada (vazia nos clientes de exemplo do data.sql)

    protected ClienteJPA() {} // O JPA precisa de um construtor vazio para criar o objeto ao ler do banco

    // Monta um ClienteJPA a partir do Cliente do domínio e da senha já criptografada, usado no cadastro (UC11)
    public ClienteJPA(Cliente cliente, String senhaCriptografada) {
        this.cpf = cliente.getCpf();
        this.nome = cliente.getNome();
        this.celular = cliente.getCelular();
        this.endereco = cliente.getEndereco();
        this.email = cliente.getEmail();
        this.senha = senhaCriptografada;
    }

    public String getSenha() {
        return senha;
    }

    // Converte para a entidade do domínio, sem a senha
    public Cliente paraDominio() {
        return new Cliente(cpf, nome, celular, endereco, email);
    }
}