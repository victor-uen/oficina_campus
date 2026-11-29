package br.edu.oficinacampus.apresentacao.acesso;

import br.edu.oficinacampus.aplicacao.acesso.*;
import br.edu.oficinacampus.dominio.acesso.Usuario;
import br.edu.oficinacampus.dominio.compartilhado.ErroDominio;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import java.net.URI;

/** Entrar, sair, criar a conta da comunidade e trocar a senha. */
@RestController
@RequestMapping("/api/acesso")
public class AcessoControlador {
    public record Credenciais(String email, String senha) { }
    public record CadastroComunidade(String nome, String email, String telefone, String profissao, String senha) { }
    public record TrocaSenha(String atual, String nova) { }
    private final AuthenticationManager login;
    private final SecurityContextRepository sessoes;
    private final UsuarioServico contas;
    private final ContaAtual atual;
    public AcessoControlador(AuthenticationManager login, SecurityContextRepository sessoes, UsuarioServico contas, ContaAtual atual) {
        this.login = login; this.sessoes = sessoes; this.contas = contas; this.atual = atual;
    }
    @GetMapping("/sessao") public Sessao sessao() { return atual.conta().map(Sessao::de).orElse(Sessao.anonima()); }

    @PostMapping("/entrar")
    public Sessao entrar(@RequestBody Credenciais c, HttpServletRequest req, HttpServletResponse res) {
        if (c == null || c.email() == null || c.senha() == null || c.email().isBlank() || c.senha().isEmpty()) throw ErroDominio.validacao("Informe o e-mail e a senha.");
        Authentication auth;
        try { auth = login.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(c.email().trim().toLowerCase(java.util.Locale.ROOT), c.senha())); }
        catch (DisabledException e) { throw new AcessoNegado("Esta conta está desativada. Fale com a organização."); }
        catch (AuthenticationException e) { throw new AcessoNegado("E-mail ou senha incorretos."); }
        iniciar(auth, req, res);
        return contas.porEmail(auth.getName()).map(Sessao::de).orElseThrow();
    }

    @PostMapping("/sair")
    public ResponseEntity<Void> sair(HttpServletRequest req, HttpServletResponse res) {
        new SecurityContextLogoutHandler().logout(req, res, SecurityContextHolder.getContext().getAuthentication());
        return ResponseEntity.noContent().build();
    }

    /** Lucas cria a própria conta da comunidade e já entra com ela. */
    @PostMapping("/cadastro")
    public ResponseEntity<Sessao> cadastrar(@RequestBody CadastroComunidade c, HttpServletRequest req, HttpServletResponse res) {
        if (c == null) throw ErroDominio.validacao("Informe os dados da conta.");
        Usuario criada = contas.cadastrarComunidade(new DadosConta(c.nome(), c.email(), Usuario.COMUNIDADE, "", c.telefone(), c.profissao()), c.senha());
        iniciar(login.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(criada.email(), c.senha())), req, res);
        return ResponseEntity.created(URI.create("/api/acesso/sessao")).body(Sessao.de(criada));
    }

    @PostMapping("/senha")
    public Sessao trocarSenha(@RequestBody TrocaSenha t) {
        Usuario u = atual.conta().orElseThrow(() -> new AcessoNegado("Entre com sua conta para continuar."));
        if (t == null) throw ErroDominio.validacao("Informe a senha atual e a nova.");
        return Sessao.de(contas.trocarSenha(u.controle().id(), t.atual(), t.nova()));
    }

    /** Nova sessão (outro identificador, contra fixação de sessão) com a autenticação gravada. */
    private void iniciar(Authentication auth, HttpServletRequest req, HttpServletResponse res) {
        req.getSession(true);
        req.changeSessionId();
        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(auth);
        SecurityContextHolder.setContext(contexto);
        sessoes.saveContext(contexto, req, res);
    }
}
