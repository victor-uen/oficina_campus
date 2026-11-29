package br.edu.oficinacampus.apresentacao.acesso;

import br.edu.oficinacampus.aplicacao.acesso.*;
import br.edu.oficinacampus.apresentacao.compartilhada.ControladorCadastro;
import br.edu.oficinacampus.dominio.acesso.Usuario;
import br.edu.oficinacampus.dominio.compartilhado.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;

/**
 * Contas de acesso, mantidas pela organização. Criar e redefinir devolvem a senha provisória no
 * cabeçalho {@code Senha-Provisoria}, uma única vez; ela não é guardada em texto.
 * Arquivar desativa a conta e restaurar reativa.
 */
@RestController
@RequestMapping("/api/registros/usuarios")
public class UsuarioControlador extends ControladorCadastro<Usuario, UsuarioFormulario> {
    public static final String CABECALHO_SENHA = "Senha-Provisoria";
    private final UsuarioServico servico;
    private final ContaAtual atual;
    public UsuarioControlador(UsuarioServico servico, ContaAtual atual) { super("usuarios", servico); this.servico = servico; this.atual = atual; }
    protected Usuario agregado(UsuarioFormulario dados, Controle controle) {
        throw new UnsupportedOperationException("Contas são montadas pelo serviço de contas.");
    }
    protected UsuarioFormulario formulario(Usuario u) { return new UsuarioFormulario(u.nome(), u.email(), u.papel(), u.instrutor(), u.telefone(), u.profissao()); }
    private static DadosConta dados(UsuarioFormulario d) { return new DadosConta(d.nome(), d.email(), d.papel(), d.instrutor(), d.telefone(), d.profissao()); }
    @Override
    public ResponseEntity<Saida<UsuarioFormulario>> criar(@RequestBody Entrada<UsuarioFormulario> entrada) {
        exigirDados(entrada);
        ContaCriada criada = servico.criarConta(dados(entrada.dados()));
        Saida<UsuarioFormulario> salvo = saida(criada.usuario());
        return ResponseEntity.created(URI.create("/api/registros/usuarios/" + salvo.id())).header(CABECALHO_SENHA, criada.senhaProvisoria()).body(salvo);
    }
    @Override
    public Saida<UsuarioFormulario> editar(@PathVariable String id, @RequestBody Entrada<UsuarioFormulario> entrada) {
        exigirDados(entrada);
        return saida(servico.editarConta(id, entrada.versao(), dados(entrada.dados())));
    }
    @Override
    public Saida<UsuarioFormulario> transitar(@PathVariable String id, @PathVariable String acao, @RequestBody Entrada<UsuarioFormulario> entrada) {
        if ("arquivar".equals(acao) && atual.conta().map(u -> u.controle().id().equals(id)).orElse(false))
            throw ErroDominio.conflito("Você não pode desativar a própria conta.");
        if (!java.util.Set.of("arquivar", "restaurar").contains(acao)) throw ErroDominio.ausente();
        return super.transitar(id, acao, entrada);
    }
    @PostMapping("/{id}/redefinir")
    public ResponseEntity<Saida<UsuarioFormulario>> redefinir(@PathVariable String id, @RequestBody Entrada<UsuarioFormulario> entrada) {
        ContaCriada c = servico.redefinirSenha(id, entrada.versao());
        return ResponseEntity.ok().header(CABECALHO_SENHA, c.senhaProvisoria()).body(saida(c.usuario()));
    }
}
