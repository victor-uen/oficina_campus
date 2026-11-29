package br.edu.oficinacampus.apresentacao.acesso;

import br.edu.oficinacampus.aplicacao.acesso.UsuarioServico;
import br.edu.oficinacampus.dominio.acesso.Usuario;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.Optional;

/**
 * A cada requisição com sessão, confere a conta no banco: conta desativada ou com outro papel encerra a sessão;
 * conta com senha provisória só acessa as rotas de acesso e as consultas públicas até trocar a senha.
 */
public class ContaAtivaFiltro extends OncePerRequestFilter {
    private final UsuarioServico contas;
    private final ObjectMapper json;
    public ContaAtivaFiltro(UsuarioServico contas, ObjectMapper json) { this.contas = contas; this.json = json; }
    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            Optional<Usuario> conta = contas.porEmail(auth.getName());
            boolean valida = conta.filter(Usuario::ativa).filter(u -> auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals(ContaAtual.autoridade(u)))).isPresent();
            if (!valida) {
                SecurityContextHolder.clearContext();
                var sessao = req.getSession(false);
                if (sessao != null) sessao.invalidate();
            } else if (conta.get().trocarSenha() && !liberadaComSenhaProvisoria(req)) {
                SegurancaConfiguracao.responder(res, json, 403, "Troque a senha provisória para continuar.");
                return;
            }
        }
        chain.doFilter(req, res);
    }
    private static boolean liberadaComSenhaProvisoria(HttpServletRequest req) {
        String caminho = req.getRequestURI().substring(req.getContextPath().length());
        return !caminho.startsWith("/api/") || caminho.startsWith("/api/acesso/") || caminho.equals("/api/meta")
            || "GET".equals(req.getMethod()) && caminho.startsWith("/api/public/") && !caminho.equals("/api/public/minhas");
    }
}
