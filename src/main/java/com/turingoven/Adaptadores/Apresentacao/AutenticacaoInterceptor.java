package com.turingoven.Adaptadores.Apresentacao;

import java.io.IOException;

import org.springframework.web.servlet.HandlerInterceptor;

import com.turingoven.Dominio.Entidades.Usuario;
import com.turingoven.Dominio.Servicos.AutenticacaoService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/* UC12: NEW — Roda antes dos Controllers e confere o token enviado no cabeçalho "Authorization: Bearer <token>"
Sem token ou com token inválido devolve 401 (não autenticado), com o perfil errado devolve 403 (proibido)
Se estiver tudo certo, guarda o usuário na requisição para o Controller saber quem está pedindo
A ConfiguracaoWeb define quais endereços passam por aqui e qual perfil cada um exige */

public class AutenticacaoInterceptor implements HandlerInterceptor {
    public static final String ATRIBUTO_USUARIO = "usuario"; // Nome usado pelos Controllers com @RequestAttribute

    private final AutenticacaoService autenticacaoService;
    private final Usuario.Perfil perfilExigido; // null aceita qualquer usuário que entrou no sistema

    public AutenticacaoInterceptor(AutenticacaoService autenticacaoService, Usuario.Perfil perfilExigido) {
        this.autenticacaoService = autenticacaoService;
        this.perfilExigido = perfilExigido;
    }

    // Retornar true deixa a requisição seguir para o Controller, false para aqui com o erro já escrito
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true; // Consulta automática do navegador antes da requisição de verdade, não leva token
        }

        Usuario usuario;
        try {
            usuario = autenticacaoService.recuperaUsuario(extraiToken(request));
        } catch (SecurityException erro) {
            return recusa(response, HttpServletResponse.SC_UNAUTHORIZED, erro.getMessage());
        }

        if (perfilExigido != null && usuario.perfil() != perfilExigido) {
            return recusa(response, HttpServletResponse.SC_FORBIDDEN, "Acesso permitido somente para o perfil " + perfilExigido);
        }

        request.setAttribute(ATRIBUTO_USUARIO, usuario);
        return true;
    }

    // "Bearer 1a2b3c..." → "1a2b3c...", devolve null se o cabeçalho não veio no formato certo
    private String extraiToken(HttpServletRequest request) {
        String cabecalho = request.getHeader("Authorization");
        if (cabecalho == null || !cabecalho.startsWith("Bearer ")) {
            return null;
        }
        return cabecalho.substring("Bearer ".length()).trim();
    }

    // Escreve o código de erro e a mensagem na resposta e impede a requisição de chegar ao Controller
    private boolean recusa(HttpServletResponse response, int codigo, String mensagem) throws IOException {
        response.setStatus(codigo);
        response.setContentType("text/plain;charset=UTF-8");
        response.getWriter().write(mensagem);
        return false;
    }
}
