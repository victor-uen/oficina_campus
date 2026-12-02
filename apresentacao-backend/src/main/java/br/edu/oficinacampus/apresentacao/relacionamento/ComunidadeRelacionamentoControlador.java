package br.edu.oficinacampus.apresentacao.relacionamento;

import br.edu.oficinacampus.aplicacao.relacionamento.FichaParticipanteServico;
import br.edu.oficinacampus.apresentacao.acesso.ContaAtual;
import br.edu.oficinacampus.apresentacao.compartilhada.ControladorCadastro.Entrada;
import br.edu.oficinacampus.apresentacao.compartilhada.ControladorCadastro.Saida;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * Portal da comunidade: vagas ocupadas (consulta aberta) e as ações de Lucas com a conta da comunidade:
 * inscrição e cancelamento, avaliação das oficinas de que participou e atendimento.
 */
@RestController
@RequestMapping("/api/public")
public class ComunidadeRelacionamentoControlador {
    private final InscricaoControlador inscricoes;
    private final AvaliacaoExperienciaControlador avaliacoes;
    private final SolicitacaoAtendimentoControlador atendimentos;
    private final FichaParticipanteServico participantes;
    private final ContaAtual conta;
    public ComunidadeRelacionamentoControlador(InscricaoControlador inscricoes, AvaliacaoExperienciaControlador avaliacoes, SolicitacaoAtendimentoControlador atendimentos, FichaParticipanteServico participantes, ContaAtual conta) {
        this.inscricoes = inscricoes; this.avaliacoes = avaliacoes; this.atendimentos = atendimentos; this.participantes = participantes; this.conta = conta;
    }
    /** Vagas ocupadas por oficina; oficinas sem participantes não aparecem. */
    @GetMapping("/vagas") public Map<String, Long> vagas() { return participantes.ocupadas(); }
    @PostMapping("/inscricoes")
    public ResponseEntity<Saida<InscricaoFormulario>> inscrever(@RequestBody Entrada<InscricaoFormulario> entrada) { return inscricoes.inscrever(entrada, conta.portal()); }
    @PostMapping("/inscricoes/{id}/cancelar")
    public Saida<InscricaoFormulario> cancelar(@PathVariable String id, @RequestBody Entrada<InscricaoFormulario> entrada) { return inscricoes.cancelarDaConta(id, entrada, conta.portal()); }
    @PostMapping("/avaliacoes")
    public ResponseEntity<Saida<AvaliacaoExperienciaFormulario>> avaliar(@RequestBody Entrada<AvaliacaoExperienciaFormulario> entrada) { return avaliacoes.avaliarPeloPortal(entrada, conta.portal()); }
    @PostMapping("/atendimentos")
    public ResponseEntity<Saida<SolicitacaoAtendimentoFormulario>> pedirAtendimento(@RequestBody Entrada<SolicitacaoAtendimentoFormulario> entrada) { return atendimentos.enviar(entrada, conta.portal()); }
}
