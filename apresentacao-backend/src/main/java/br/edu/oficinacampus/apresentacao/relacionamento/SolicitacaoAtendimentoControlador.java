package br.edu.oficinacampus.apresentacao.relacionamento;

import br.edu.oficinacampus.dominio.relacionamento.SolicitacaoAtendimento;
import br.edu.oficinacampus.aplicacao.relacionamento.SolicitacaoAtendimentoServico;
import br.edu.oficinacampus.apresentacao.acesso.ContaPortal;
import br.edu.oficinacampus.dominio.compartilhado.*;
import br.edu.oficinacampus.apresentacao.compartilhada.ControladorCadastro;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Atendimentos: chegam pelo portal da comunidade. A organização consulta, responde (situação e resposta),
 * arquiva e restaura; não cadastra nem edita o que Lucas escreveu.
 */
@RestController
@RequestMapping("/api/registros/atendimentos")
public class SolicitacaoAtendimentoControlador extends ControladorCadastro<SolicitacaoAtendimento, SolicitacaoAtendimentoFormulario> {
    private static final String ENVIADO_PELO_PORTAL = "Atendimentos são enviados pelo portal da comunidade; a organização responde.";
    private final SolicitacaoAtendimentoServico servico;
    public SolicitacaoAtendimentoControlador(SolicitacaoAtendimentoServico servico) { super("atendimentos", servico); this.servico = servico; }
    protected SolicitacaoAtendimento agregado(SolicitacaoAtendimentoFormulario dados, Controle controle) {
        return new SolicitacaoAtendimento(controle, dados.assunto(), dados.descricao(), dados.categoria(), dados.situacao(), dados.resposta(), "");
    }
    protected SolicitacaoAtendimentoFormulario formulario(SolicitacaoAtendimento a) {
        return new SolicitacaoAtendimentoFormulario(a.assunto(), a.descricao(), a.categoria(), a.situacao(), a.resposta());
    }
    @Override public ResponseEntity<Saida<SolicitacaoAtendimentoFormulario>> criar(@RequestBody Entrada<SolicitacaoAtendimentoFormulario> entrada) { throw ErroDominio.conflito(ENVIADO_PELO_PORTAL); }
    @Override public Saida<SolicitacaoAtendimentoFormulario> editar(@PathVariable String id, @RequestBody Entrada<SolicitacaoAtendimentoFormulario> entrada) { throw ErroDominio.conflito(ENVIADO_PELO_PORTAL); }
    /** Resposta da organização: informe a situação (Respondido ou Encerrado) e a resposta. */
    @PostMapping("/{id}/responder")
    public Saida<SolicitacaoAtendimentoFormulario> responder(@PathVariable String id, @RequestBody Entrada<SolicitacaoAtendimentoFormulario> entrada) {
        exigirDados(entrada);
        return saida(servico.responder(id, entrada.versao(), entrada.dados().situacao(), entrada.dados().resposta()));
    }
    /** Envio pelo portal, com a conta de Lucas. */
    public ResponseEntity<Saida<SolicitacaoAtendimentoFormulario>> enviar(Entrada<SolicitacaoAtendimentoFormulario> entrada, ContaPortal conta) {
        exigirDados(entrada);
        return criada(servico.enviar(conta.id(), c -> agregado(entrada.dados(), c)));
    }
}
