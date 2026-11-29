package br.edu.oficinacampus.apresentacao.relacionamento;

import br.edu.oficinacampus.aplicacao.relacionamento.FichaParticipanteServico;
import br.edu.oficinacampus.apresentacao.acesso.ContaAtual;
import br.edu.oficinacampus.apresentacao.compartilhada.ControladorCadastro.Entrada;
import br.edu.oficinacampus.apresentacao.compartilhada.ControladorCadastro.Saida;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * Portal da comunidade: vagas ocupadas (consulta aberta) e os envios de Lucas com a conta da comunidade:
 * manifestação de interesse, avaliação das oficinas de que participou e atendimento.
 */
@RestController
@RequestMapping("/api/public")
public class ComunidadeRelacionamentoControlador {
    private final ManifestacaoInteresseControlador interesses;
    private final AvaliacaoExperienciaControlador avaliacoes;
    private final SolicitacaoAtendimentoControlador atendimentos;
    private final FichaParticipanteServico participantes;
    private final ContaAtual conta;
    public ComunidadeRelacionamentoControlador(ManifestacaoInteresseControlador interesses, AvaliacaoExperienciaControlador avaliacoes, SolicitacaoAtendimentoControlador atendimentos, FichaParticipanteServico participantes, ContaAtual conta) {
        this.interesses = interesses; this.avaliacoes = avaliacoes; this.atendimentos = atendimentos; this.participantes = participantes; this.conta = conta;
    }
    /** Vagas ocupadas por oficina; oficinas sem participantes não aparecem. */
    @GetMapping("/vagas") public Map<String, Long> vagas() { return participantes.ocupadas(); }
    @PostMapping("/interesses")
    public ResponseEntity<Saida<ManifestacaoInteresseFormulario>> manifestarInteresse(@RequestBody Entrada<ManifestacaoInteresseFormulario> entrada) { return interesses.manifestar(entrada, conta.portal()); }
    @PostMapping("/avaliacoes")
    public ResponseEntity<Saida<AvaliacaoExperienciaFormulario>> avaliar(@RequestBody Entrada<AvaliacaoExperienciaFormulario> entrada) { return avaliacoes.avaliarPeloPortal(entrada, conta.portal()); }
    @PostMapping("/atendimentos")
    public ResponseEntity<Saida<SolicitacaoAtendimentoFormulario>> pedirAtendimento(@RequestBody Entrada<SolicitacaoAtendimentoFormulario> entrada) { return atendimentos.enviar(entrada, conta.portal()); }
}
