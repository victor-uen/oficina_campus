package br.edu.oficinacampus.apresentacao.acesso;

import br.edu.oficinacampus.aplicacao.acesso.UsuarioServico;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.*;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.*;
import java.io.IOException;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Login por sessão (cookie JSESSIONID) com o Spring Security. A interface e a API ficam na mesma origem;
 * o token CSRF vai no cookie XSRF-TOKEN e volta no cabeçalho X-XSRF-TOKEN.
 * <ul>
 *   <li>Sem login: interface, metadados e consultas públicas do portal (oficinas, vagas, conteúdo e perguntas frequentes).</li>
 *   <li>Comunidade (Lucas): envios do portal e Minhas inscrições.</li>
 *   <li>Organização (Marina) e Apoio (Beatriz): /api/registros, conforme {@link Permissoes}.</li>
 * </ul>
 */
@Configuration
@EnableWebSecurity
public class SegurancaConfiguracao {
    @Bean public SecurityContextRepository repositorioDeSessao() { return new HttpSessionSecurityContextRepository(); }

    @Bean public UserDetailsService contasParaLogin(UsuarioServico contas) {
        return email -> contas.porEmail(email).map(u -> User.withUsername(u.email()).password(u.senha())
                .authorities(ContaAtual.autoridade(u)).disabled(!u.ativa()).build())
            .orElseThrow(() -> new UsernameNotFoundException("Conta não encontrada."));
    }

    @Bean public AuthenticationManager gerenciadorDeLogin(UserDetailsService contas, PasswordEncoder codificador) {
        DaoAuthenticationProvider provedor = new DaoAuthenticationProvider(contas);
        provedor.setPasswordEncoder(codificador);
        return new ProviderManager(provedor);
    }

    @Bean public SecurityFilterChain seguranca(HttpSecurity http, Permissoes permissoes, UsuarioServico contas, SecurityContextRepository sessao, ObjectMapper json) throws Exception {
        // Filtro criado aqui (e não como @Component) para rodar só dentro da cadeia do Spring Security.
        ContaAtivaFiltro contaAtiva = new ContaAtivaFiltro(contas, json);
        http.securityContext(c -> c.securityContextRepository(sessao))
            .csrf(c -> c.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()).csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
            .addFilterAfter(new CsrfCookieFiltro(), BasicAuthenticationFilter.class)
            .addFilterAfter(contaAtiva, CsrfCookieFiltro.class)
            .formLogin(f -> f.disable()).httpBasic(b -> b.disable()).logout(l -> l.disable()).requestCache(r -> r.disable())
            .exceptionHandling(e -> e
                .authenticationEntryPoint((req, res, ex) -> responder(res, json, 401, "Entre com sua conta para continuar."))
                .accessDeniedHandler((req, res, ex) -> responder(res, json, 403, ex instanceof CsrfException
                    ? "A página ficou desatualizada. Recarregue e tente novamente."
                    : req.getUserPrincipal() == null ? "Entre com sua conta para continuar." : "Seu perfil não tem permissão para esta ação.")))
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.GET, "/api/meta", "/api/acesso/sessao", "/api/public/oficinas", "/api/public/vagas", "/api/public/conteudo", "/api/public/faq").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/acesso/entrar", "/api/acesso/cadastro").permitAll()
                .requestMatchers("/api/acesso/**").authenticated()
                .requestMatchers("/api/public/**").hasRole("COMUNIDADE")
                .requestMatchers("/api/historico").hasRole("ORGANIZACAO")
                .requestMatchers("/api/registros/**").access(registros(permissoes))
                .requestMatchers("/api/**").denyAll()
                .anyRequest().permitAll());
        return http.build();
    }

    /** /api/registros/{modulo}/...: consulta com GET, alteração nos demais métodos. */
    private static AuthorizationManager<RequestAuthorizationContext> registros(Permissoes permissoes) {
        return (Supplier<Authentication> autenticacao, RequestAuthorizationContext contexto) -> {
            Authentication auth = autenticacao.get();
            if (auth == null || auth instanceof AnonymousAuthenticationToken || !auth.isAuthenticated()) return new AuthorizationDecision(false);
            String perfil = auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).filter(x -> x.startsWith("ROLE_"))
                .map(x -> x.substring(5).toLowerCase(java.util.Locale.ROOT)).findFirst().orElse("");
            HttpServletRequest req = contexto.getRequest();
            String[] partes = req.getRequestURI().substring(req.getContextPath().length()).split("/");
            String modulo = partes.length > 3 ? partes[3] : "";
            boolean leitura = "GET".equals(req.getMethod()) || "HEAD".equals(req.getMethod());
            return new AuthorizationDecision(leitura ? permissoes.podeConsultar(perfil, modulo) : permissoes.podeAlterar(perfil, modulo));
        };
    }

    static void responder(HttpServletResponse res, ObjectMapper json, int status, String mensagem) throws IOException {
        res.setStatus(status);
        res.setContentType("application/json;charset=UTF-8");
        json.writeValue(res.getOutputStream(), Map.of("mensagem", mensagem));
    }
}
