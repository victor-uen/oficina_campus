package br.edu.oficinacampus.apresentacao.acesso;

import br.edu.oficinacampus.aplicacao.operacao.SugestaoOficinaServico;
import br.edu.oficinacampus.aplicacao.relacionamento.*;
import br.edu.oficinacampus.apresentacao.compartilhada.ControladorCadastro.Saida;
import br.edu.oficinacampus.apresentacao.operacao.*;
import br.edu.oficinacampus.apresentacao.relacionamento.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Set;

/** Minhas inscrições: o que a conta de Lucas enviou pelo portal e as respostas da organização. */
@RestController
@RequestMapping("/api/public")
public class MinhasInscricoesControlador {
    public record Inscricoes(List<Saida<ManifestacaoInteresseFormulario>> interesses, Set<String> participacoes, List<Saida<AvaliacaoExperienciaFormulario>> avaliacoes,
                             List<Saida<SolicitacaoAtendimentoFormulario>> atendimentos, List<Saida<SugestaoOficinaFormulario>> sugestoes) { }
    private final ContaAtual conta;
    private final ManifestacaoInteresseServico interesses; private final ManifestacaoInteresseControlador interessesApi;
    private final FichaParticipanteServico participantes;
    private final AvaliacaoExperienciaServico avaliacoes; private final AvaliacaoExperienciaControlador avaliacoesApi;
    private final SolicitacaoAtendimentoServico atendimentos; private final SolicitacaoAtendimentoControlador atendimentosApi;
    private final SugestaoOficinaServico sugestoes; private final SugestaoOficinaControlador sugestoesApi;
    public MinhasInscricoesControlador(ContaAtual conta, ManifestacaoInteresseServico interesses, ManifestacaoInteresseControlador interessesApi, FichaParticipanteServico participantes,
                                       AvaliacaoExperienciaServico avaliacoes, AvaliacaoExperienciaControlador avaliacoesApi, SolicitacaoAtendimentoServico atendimentos,
                                       SolicitacaoAtendimentoControlador atendimentosApi, SugestaoOficinaServico sugestoes, SugestaoOficinaControlador sugestoesApi) {
        this.conta = conta; this.interesses = interesses; this.interessesApi = interessesApi; this.participantes = participantes; this.avaliacoes = avaliacoes;
        this.avaliacoesApi = avaliacoesApi; this.atendimentos = atendimentos; this.atendimentosApi = atendimentosApi; this.sugestoes = sugestoes; this.sugestoesApi = sugestoesApi;
    }
    @GetMapping("/minhas")
    public Inscricoes minhas() {
        ContaPortal c = conta.portal();
        return new Inscricoes(interesses.daConta(c.id()).stream().map(interessesApi::exibir).toList(), participantes.oficinasDoEmail(c.email()),
            avaliacoes.daConta(c.id()).stream().map(avaliacoesApi::exibir).toList(), atendimentos.daConta(c.id()).stream().map(atendimentosApi::exibir).toList(),
            sugestoes.daConta(c.id()).stream().map(sugestoesApi::exibir).toList());
    }
}
