package br.edu.oficinacampus.apresentacao.acesso;

import br.edu.oficinacampus.aplicacao.operacao.SugestaoOficinaServico;
import br.edu.oficinacampus.aplicacao.relacionamento.*;
import br.edu.oficinacampus.apresentacao.cadastros.*;
import br.edu.oficinacampus.apresentacao.compartilhada.ControladorCadastro.Saida;
import br.edu.oficinacampus.apresentacao.conteudo.*;
import br.edu.oficinacampus.apresentacao.operacao.*;
import br.edu.oficinacampus.apresentacao.recursos.*;
import br.edu.oficinacampus.apresentacao.relacionamento.*;
import br.edu.oficinacampus.dominio.compartilhado.ErroDominio;
import br.edu.oficinacampus.dominio.relacionamento.Inscricao;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Minhas inscrições: o que a conta de Lucas fez pelo portal e as respostas da organização.
 * O menu da oficina reúne, só para quem está inscrito, tudo o que Lucas precisa para participar.
 */
@RestController
@RequestMapping("/api/public")
public class MinhasInscricoesControlador {
    public record Inscricoes(List<Saida<InscricaoFormulario>> inscricoes, Set<String> participacoes, List<Saida<AvaliacaoExperienciaFormulario>> avaliacoes,
                             List<Saida<SolicitacaoAtendimentoFormulario>> atendimentos, List<Saida<SugestaoOficinaFormulario>> sugestoes) { }
    /** Menu da oficina (somente consulta): a inscrição, a oficina com o link da reunião, a preparação publicada e os recursos. */
    public record MenuOficina(Saida<InscricaoFormulario> inscricao, Saida<OficinaPortal> oficina, List<Object> preparacao, List<Object> recursos) { }
    private final ContaAtual conta;
    private final InscricaoServico inscricoes; private final InscricaoControlador inscricoesApi;
    private final FichaParticipanteServico participantes;
    private final AvaliacaoExperienciaServico avaliacoes; private final AvaliacaoExperienciaControlador avaliacoesApi;
    private final SolicitacaoAtendimentoServico atendimentos; private final SolicitacaoAtendimentoControlador atendimentosApi;
    private final SugestaoOficinaServico sugestoes; private final SugestaoOficinaControlador sugestoesApi;
    private final ComunidadeCadastrosControlador oficinas;
    private final MaterialApoioControlador materiais; private final GuiaPreparacaoControlador guias; private final LeituraComplementarControlador leituras;
    private final KitMateriaisControlador kits; private final RecursoAcessibilidadeControlador acessibilidade;
    public MinhasInscricoesControlador(ContaAtual conta, InscricaoServico inscricoes, InscricaoControlador inscricoesApi, FichaParticipanteServico participantes,
                                       AvaliacaoExperienciaServico avaliacoes, AvaliacaoExperienciaControlador avaliacoesApi, SolicitacaoAtendimentoServico atendimentos,
                                       SolicitacaoAtendimentoControlador atendimentosApi, SugestaoOficinaServico sugestoes, SugestaoOficinaControlador sugestoesApi,
                                       ComunidadeCadastrosControlador oficinas, MaterialApoioControlador materiais, GuiaPreparacaoControlador guias,
                                       LeituraComplementarControlador leituras, KitMateriaisControlador kits, RecursoAcessibilidadeControlador acessibilidade) {
        this.conta = conta; this.inscricoes = inscricoes; this.inscricoesApi = inscricoesApi; this.participantes = participantes; this.avaliacoes = avaliacoes;
        this.avaliacoesApi = avaliacoesApi; this.atendimentos = atendimentos; this.atendimentosApi = atendimentosApi; this.sugestoes = sugestoes; this.sugestoesApi = sugestoesApi;
        this.oficinas = oficinas; this.materiais = materiais; this.guias = guias; this.leituras = leituras; this.kits = kits; this.acessibilidade = acessibilidade;
    }
    @GetMapping("/minhas")
    public Inscricoes minhas() {
        ContaPortal c = conta.portal();
        return new Inscricoes(inscricoes.daConta(c.id()).stream().map(inscricoesApi::exibir).toList(), participantes.oficinasDoEmail(c.email()),
            avaliacoes.daConta(c.id()).stream().map(avaliacoesApi::exibir).toList(), atendimentos.daConta(c.id()).stream().map(atendimentosApi::exibir).toList(),
            sugestoes.daConta(c.id()).stream().map(sugestoesApi::exibir).toList());
    }
    @GetMapping("/minhas/oficinas/{oficina}")
    public MenuOficina menu(@PathVariable String oficina) {
        ContaPortal c = conta.portal();
        Inscricao inscricao = inscricoes.confirmada(c.id(), oficina)
            .orElseThrow(() -> new ErroDominio(ErroDominio.Motivo.AUSENTE, "Você não está inscrito nesta oficina."));
        List<Object> preparacao = new ArrayList<>();
        preparacao.addAll(materiais.listar("", "VISIVEL", oficina, 0, 100).items());
        preparacao.addAll(guias.listar("", "VISIVEL", oficina, 0, 100).items());
        preparacao.addAll(leituras.listar("", "VISIVEL", oficina, 0, 100).items());
        List<Object> recursos = new ArrayList<>();
        recursos.addAll(kits.listar("", "ATIVO", oficina, 0, 100).items());
        recursos.addAll(acessibilidade.listar("", "ATIVO", oficina, 0, 100).items());
        return new MenuOficina(inscricoesApi.exibir(inscricao), oficinas.exibir(oficinas.oficina(oficina), true), List.copyOf(preparacao), List.copyOf(recursos));
    }
}
