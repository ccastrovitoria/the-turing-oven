package com.turingoven.Adaptadores.Apresentacao;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.turingoven.Dominio.Entidades.Usuario;
import com.turingoven.Dominio.Servicos.AutenticacaoService;

/* UC12: NEW — Define quais endereços exigem entrar no sistema e com qual perfil, seguindo o enunciado
(Adm) UC1 a UC4 e a reposição de estoque → só ADMINISTRADOR
(A) UC5 (cardápio) → qualquer usuário que entrou
(A) UC6 a UC10 (pedidos) → só CLIENTE, porque o pedido é sempre do cliente que entrou
Os endereços que não aparecem aqui ficam abertos: "/", POST /cliente (UC11), POST /cliente/entrar (UC12) e o console /h2 */

@Configuration // Informa ao Spring que essa classe guarda configurações da aplicação
public class ConfiguracaoWeb implements WebMvcConfigurer {
    private final AutenticacaoService autenticacaoService;

    public ConfiguracaoWeb(AutenticacaoService autenticacaoService) {
        this.autenticacaoService = autenticacaoService;
    }

    // O Spring chama este método ao iniciar e passa a rodar cada AutenticacaoInterceptor antes dos endereços indicados
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AutenticacaoInterceptor(autenticacaoService, Usuario.Perfil.ADMINISTRADOR))
            .addPathPatterns("/cardapio/lista", "/cardapio/*/atual", "/politicas-desconto/**", "/estoque/**");

        registry.addInterceptor(new AutenticacaoInterceptor(autenticacaoService, null))
            .addPathPatterns("/cardapio");

        registry.addInterceptor(new AutenticacaoInterceptor(autenticacaoService, Usuario.Perfil.CLIENTE))
            .addPathPatterns("/pedido", "/pedido/**");
    }
}
