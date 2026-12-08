package br.edu.oficinacampus.aplicacao.relacionamento;

import br.edu.oficinacampus.dominio.relacionamento.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.aplicacao.compartilhada.ServicoVinculadoOficina;
import br.edu.oficinacampus.dominio.cadastros.*;
import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Participantes de cada oficina. As vagas ocupadas são os participantes ativos;
 * arquivar um participante libera a vaga.
 *
 * <p>Concorrência: criar, editar e mudar o estado de um participante são métodos {@code synchronized}.
 * Contar as vagas e gravar o participante acontecem dentro do mesmo bloqueio, então duas inscrições
 * simultâneas nunca ocupam a mesma última vaga: a segunda só confere as vagas depois que a primeira
 * foi gravada e recebe "Vagas esgotadas". O bloqueio vale para um único servidor (ver docs/fccpd.md).
 */
public final class FichaParticipanteServico extends ServicoVinculadoOficina<FichaParticipante> {
    private final OficinaRepositorio oficinas;
    private final InscricaoRepositorio inscricoes;
    public FichaParticipanteServico(FichaParticipanteRepositorio repositorio, Eventos eventos, OficinaRepositorio oficinas, InscricaoRepositorio inscricoes) {
        super(repositorio, eventos, "participantes", new PoliticaCiclo.Padrao(), oficinas);
        this.oficinas = oficinas;
        this.inscricoes = inscricoes;
    }
    @Override
    public synchronized FichaParticipante criar(Function<Controle, FichaParticipante> fabrica) { return super.criar(fabrica); }
    @Override
    public synchronized FichaParticipante editar(String id, Long versao, Function<Controle, FichaParticipante> fabrica) { return super.editar(id, versao, fabrica); }
    @Override
    public synchronized FichaParticipante transitar(String id, Long versao, String acao) { return super.transitar(id, versao, acao); }
    @Override
    protected void conferir(FichaParticipante novo, FichaParticipante anterior) {
        super.conferir(novo, anterior);
        if (anterior != null && !novo.oficina().equals(anterior.oficina()) && inscricao(novo).isPresent())
            throw ErroDominio.conflito("Este participante se inscreveu pelo portal nesta oficina. A oficina não pode ser trocada.");
        if (anterior == null || !novo.oficina().equals(anterior.oficina())) exigirVaga(novo.oficina(), novo.controle().id());
    }
    /** Participante criado por uma inscrição só sai ou volta pela inscrição (cancelar ou se inscrever de novo). */
    @Override
    protected void conferirTransicao(FichaParticipante novo, FichaParticipante anterior) {
        boolean arquivando = novo.controle().estado() != Estado.ATIVO && anterior.controle().estado() == Estado.ATIVO;
        boolean restaurando = novo.controle().estado() == Estado.ATIVO && anterior.controle().estado() != Estado.ATIVO;
        Optional<Inscricao> inscricao = inscricao(novo);
        if (arquivando && inscricao.filter(Inscricao::confirmada).isPresent())
            throw ErroDominio.conflito("Este participante se inscreveu pelo portal. Para liberar a vaga, cancele a inscrição em Inscrições.");
        if (restaurando && inscricao.isPresent())
            throw ErroDominio.conflito("A vaga foi liberada pelo cancelamento da inscrição. Para voltar, a pessoa se inscreve de novo pelo portal.");
        if (restaurando) exigirVaga(novo.oficina(), novo.controle().id());
    }
    private Optional<Inscricao> inscricao(FichaParticipante participante) {
        String id = participante.controle().id();
        return inscricoes.listar().stream().filter(i -> id.equals(i.participante())).findFirst();
    }
    /** Vagas ocupadas por oficina (participantes ativos). */
    public Map<String, Long> ocupadas() {
        return listar().stream().filter(p -> p.controle().estado() == Estado.ATIVO)
            .collect(Collectors.groupingBy(FichaParticipante::oficina, Collectors.counting()));
    }
    /** Oficinas em que o e-mail aparece como participante ativo. */
    public java.util.Set<String> oficinasDoEmail(String email) {
        return listar().stream().filter(p -> p.controle().estado() == Estado.ATIVO && p.email().equalsIgnoreCase(email))
            .map(FichaParticipante::oficina).collect(Collectors.toSet());
    }
    /** Lança conflito quando a oficina não tem mais vagas. */
    public void exigirVaga(String oficina, String ignorar) {
        Oficina o = oficinas.buscar(oficina).orElseThrow(() -> ErroDominio.validacao("Oficina não encontrada. Escolha uma oficina do cadastro."));
        long ocupadas = listar().stream().filter(p -> p.controle().estado() == Estado.ATIVO && oficina.equals(p.oficina()) && !p.controle().id().equals(ignorar)).count();
        if (ocupadas >= o.limite()) throw ErroDominio.conflito("Vagas esgotadas: a oficina \"" + o.titulo() + "\" já tem " + ocupadas + " de " + o.limite() + " participantes.");
    }
    protected List<String> valoresPesquisa(FichaParticipante agregado) {
        return List.of(Objects.toString(agregado.nome(), ""), Objects.toString(agregado.email(), ""), Objects.toString(agregado.telefone(), ""),
            Objects.toString(agregado.profissao(), ""), Objects.toString(agregado.observacoes(), ""));
    }
}
