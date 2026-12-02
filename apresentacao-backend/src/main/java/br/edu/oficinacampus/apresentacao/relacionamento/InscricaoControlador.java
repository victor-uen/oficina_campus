package br.edu.oficinacampus.apresentacao.relacionamento;

import br.edu.oficinacampus.dominio.relacionamento.Inscricao;
import br.edu.oficinacampus.aplicacao.relacionamento.InscricaoServico;
import br.edu.oficinacampus.dominio.compartilhado.*;
import br.edu.oficinacampus.apresentacao.compartilhada.ControladorCadastro;
import br.edu.oficinacampus.apresentacao.acesso.ContaPortal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Inscrições. Lucas se inscreve pelo portal; aqui a organização consulta as inscrições de cada oficina
 * e pode cancelar uma delas, o que libera a vaga. Não há cadastro manual, edição nem arquivamento.
 */
@RestController
@RequestMapping("/api/registros/inscricoes")
public class InscricaoControlador extends ControladorCadastro<Inscricao, InscricaoFormulario> {
    private final InscricaoServico servico;
    public InscricaoControlador(InscricaoServico servico) { super("inscricoes", servico); this.servico = servico; }
    protected Inscricao agregado(InscricaoFormulario dados, Controle controle) {
        return new Inscricao(controle, dados.nome(), dados.email(), dados.telefone(), dados.profissao(), dados.oficina(), dados.situacao());
    }
    protected InscricaoFormulario formulario(Inscricao agregado) {
        return new InscricaoFormulario(agregado.nome(), agregado.email(), agregado.telefone(), agregado.profissao(), agregado.oficina(), agregado.situacao());
    }
    @Override
    public ResponseEntity<Saida<InscricaoFormulario>> criar(@RequestBody Entrada<InscricaoFormulario> entrada) {
        throw ErroDominio.conflito("As inscrições são feitas pela própria pessoa no portal da comunidade.");
    }
    /**
     * Inscrição pelo portal com a conta de Lucas: nome, e-mail, telefone e profissão vêm da conta, e a
     * inscrição já nasce confirmada (se houver vaga).
     */
    public ResponseEntity<Saida<InscricaoFormulario>> inscrever(Entrada<InscricaoFormulario> entrada, ContaPortal conta) {
        exigirDados(entrada);
        InscricaoFormulario d = entrada.dados();
        if (d.situacao() != null && !d.situacao().isBlank() && !Inscricao.CONFIRMADA.equals(d.situacao()))
            throw ErroDominio.validacao("A situação da inscrição é definida pelo sistema.");
        return criada(servico.inscrever(conta.id(), c -> new Inscricao(c, conta.nome(), conta.email(), conta.telefone(), conta.profissao(), d.oficina(), Inscricao.CONFIRMADA)));
    }
    /** Cancelamento pela organização. */
    @PostMapping("/{id}/cancelar")
    public Saida<InscricaoFormulario> cancelar(@PathVariable String id, @RequestBody Entrada<InscricaoFormulario> entrada) {
        return saida(servico.cancelar(id, entrada.versao()));
    }
    /** Cancelamento por Lucas, somente da própria inscrição. */
    public Saida<InscricaoFormulario> cancelarDaConta(String id, Entrada<InscricaoFormulario> entrada, ContaPortal conta) {
        return saida(servico.cancelarDaConta(conta.id(), id, entrada.versao()));
    }
}
