package br.edu.oficinacampus.apresentacao.acesso;

import br.edu.oficinacampus.aplicacao.acesso.UsuarioServico;
import br.edu.oficinacampus.dominio.acesso.Usuario;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import java.util.Optional;

/** Conta da sessão atual, lida a cada requisição para refletir desativações e mudanças de papel. */
@Component
public class ContaAtual {
    private final UsuarioServico contas;
    public ContaAtual(UsuarioServico contas) { this.contas = contas; }
    public Optional<Usuario> conta() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) return Optional.empty();
        return contas.porEmail(auth.getName()).filter(Usuario::ativa);
    }
    /** Conta da comunidade que envia pelo portal; a autorização das rotas já exige o papel Comunidade. */
    public ContaPortal portal() {
        Usuario u = conta().filter(Usuario::daComunidade).orElseThrow(() -> new AcessoNegado("Entre com sua conta da comunidade para continuar."));
        return new ContaPortal(u.controle().id(), u.nome(), u.email(), u.telefone(), u.profissao());
    }
    /** Papel do Spring Security para cada papel do domínio. */
    public static String perfil(Usuario u) {
        return switch (u.papel()) { case Usuario.ORGANIZACAO -> "organizacao"; case Usuario.APOIO -> "apoio"; default -> "comunidade"; };
    }
    public static String autoridade(Usuario u) { return "ROLE_" + perfil(u).toUpperCase(java.util.Locale.ROOT); }
}
