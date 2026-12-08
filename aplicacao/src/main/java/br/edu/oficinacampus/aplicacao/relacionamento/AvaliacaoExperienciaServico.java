package br.edu.oficinacampus.aplicacao.relacionamento;

import br.edu.oficinacampus.dominio.relacionamento.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.aplicacao.compartilhada.ServicoVinculadoOficina;
import br.edu.oficinacampus.dominio.cadastros.OficinaRepositorio;
import br.edu.oficinacampus.dominio.compartilhado.*;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Avaliações: só são aceitas depois que a oficina acontece. Pelo portal, somente quem participou
 * da oficina avalia, uma vez por oficina.
 */
public final class AvaliacaoExperienciaServico extends ServicoVinculadoOficina<AvaliacaoExperiencia> {
    private final OficinaRepositorio oficinas;
    private final FichaParticipanteServico participantes;
    private final Clock relogio;
    public AvaliacaoExperienciaServico(AvaliacaoExperienciaRepositorio repositorio, Eventos eventos, OficinaRepositorio oficinas, FichaParticipanteServico participantes, Clock relogio) {
        super(repositorio, eventos, "avaliacoes", new PoliticaCiclo.Padrao(), oficinas);
        this.oficinas = oficinas; this.participantes = participantes; this.relogio = relogio;
    }
    @Override
    protected void conferir(AvaliacaoExperiencia nova, AvaliacaoExperiencia anterior) {
        super.conferir(nova, anterior);
        if (anterior != null && nova.oficina().equals(anterior.oficina())) return;
        LocalDateTime agora = LocalDateTime.now(relogio);
        oficinas.buscar(nova.oficina()).filter(o -> !o.realizada(agora)).ifPresent(o -> {
            throw ErroDominio.conflito("A oficina \"" + o.titulo() + "\" ainda não aconteceu. A avaliação fica disponível depois do término.");
        });
    }
    /** Avaliação enviada pelo portal: a conta precisa ter participado da oficina e avalia uma única vez. */
    public AvaliacaoExperiencia avaliarPeloPortal(String usuario, String email, Function<Controle, AvaliacaoExperiencia> fabrica) {
        return criar(c -> {
            var nova = fabrica.apply(c).comUsuario(usuario);
            if (!participantes.oficinasDoEmail(email).contains(nova.oficina()))
                throw ErroDominio.conflito("Somente quem participou da oficina pode avaliá-la.");
            if (listar().stream().anyMatch(a -> usuario.equals(a.usuario()) && a.oficina().equals(nova.oficina())))
                throw ErroDominio.conflito("Você já avaliou esta oficina.");
            return nova;
        });
    }
    /** A organização pode corrigir a avaliação; a conta que avaliou é preservada. */
    @Override
    public AvaliacaoExperiencia editar(String id, Long versao, Function<Controle, AvaliacaoExperiencia> fabrica) {
        String autor = consultar(id).usuario();
        return super.editar(id, versao, c -> fabrica.apply(c).comUsuario(autor));
    }
    /** Avaliações enviadas por uma conta. */
    public List<AvaliacaoExperiencia> daConta(String usuario) { return listar().stream().filter(a -> usuario.equals(a.usuario())).toList(); }
    protected List<String> valoresPesquisa(AvaliacaoExperiencia agregado) {
        return List.of(Objects.toString(agregado.nota(), ""), Objects.toString(agregado.aspecto(), ""), Objects.toString(agregado.comentario(), ""), Objects.toString(agregado.nome(), ""));
    }
}
