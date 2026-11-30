package com.turingoven.Dominio.Entidades;

/* UC12: NEW — Quem entrou no sistema: o e-mail, o CPF (só clientes têm) e o perfil, que define o que a
pessoa pode acessar (administrador: UC1 a UC4, cliente: UC5 a UC10) */

public record Usuario(String email, String cpf, Perfil perfil) {

    // Os dois tipos de usuário do sistema
    public enum Perfil {
        CLIENTE,
        ADMINISTRADOR
    }
}
