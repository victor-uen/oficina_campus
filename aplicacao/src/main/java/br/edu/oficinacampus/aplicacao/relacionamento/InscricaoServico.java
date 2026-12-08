package br.edu.oficinacampus.aplicacao.relacionamento;

import br.edu.oficinacampus.dominio.relacionamento.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.aplicacao.compartilhada.ServicoVinculadoOficina;
import br.edu.oficinacampus.dominio.cadastros.*;
import br.edu.oficinacampus.dominio.compartilhado.*;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Inscrições feitas por Lucas no portal. Se houver vaga, a inscrição é confirmada na hora e cria o
 * participante da oficina. Cancelar (Lucas ou a organização) arquiva esse participante e libera a vaga;
 * depois de cancelar, a pessoa pode se inscrever de novo se ainda houver vaga.
 * Não há cadastro manual, edição nem arquivamento de inscrições.
 *
 * <p>Concorrência: {@code inscrever} e {@code cancelar} são {@code synchronized}, então o servidor processa
 * uma inscrição por vez. Assim a mesma conta não se inscreve duas vezes na mesma oficina ao clicar
 * duas vezes. A disputa pela última vaga é resolvida em {@link FichaParticipanteServico}.
 */
public final class InscricaoServico extends ServicoVinculadoOficina<Inscricao> {
    private final OficinaRepositorio oficinas;
    private final FichaParticipanteServico participantes;
    private final Clock relogio;
    public InscricaoServico(InscricaoRepositorio repositorio, Eventos eventos, OficinaRepositorio oficinas, FichaParticipanteServico participantes, Clock relogio) {
        super(repositorio, eventos, "inscricoes", new PoliticaCiclo.Padrao(), oficinas);
        this.oficinas = oficinas; this.participantes = participantes; this.relogio = relogio;
    }
    /**
     * Inscrição pelo portal com a conta da comunidade. Confere a oficina e a inscrição repetida e então
     * cria o participante, o que ocupa a vaga (ou recusa com "Vagas esgotadas").
     */
    public synchronized Inscricao inscrever(String usuario, Function<Controle, Inscricao> fabrica) {
        return criar(c -> {
            Inscricao nova = fabrica.apply(c);
            if (!nova.confirmada()) throw ErroDominio.validacao("Uma nova inscrição começa confirmada.");
            oficinaAberta(nova.oficina());
            if (confirmada(usuario, nova.oficina()).isPresent())
                throw ErroDominio.conflito("Você já está inscrito nesta oficina. Veja em Minhas inscrições.");
            FichaParticipante participante = participantes.criar(p -> new FichaParticipante(p, nova.nome(), nova.email(), nova.telefone(), nova.profissao(),
                "Inscrição pelo portal.", nova.oficina()));
            return nova.comVinculos(usuario, participante.controle().id());
        });
    }
    /** Cancela a inscrição e libera a vaga: o participante criado por ela é arquivado. */
    public synchronized Inscricao cancelar(String id, Long versao) {
        Inscricao cancelada = alterar(id, versao, atual -> {
            if (!atual.confirmada()) throw ErroDominio.conflito("Esta inscrição já foi cancelada.");
            Oficina oficina = oficinas.buscar(atual.oficina()).orElseThrow(ErroDominio::ausente);
            if (oficina.realizada(LocalDateTime.now(relogio))) throw ErroDominio.conflito("A oficina já aconteceu: a inscrição não pode mais ser cancelada.");
            return atual.cancelada();
        });
        if (!cancelada.participante().isEmpty()) {
            FichaParticipante p = participantes.consultar(cancelada.participante());
            if (p.controle().estado() == Estado.ATIVO) participantes.transitar(p.controle().id(), p.controle().versao(), "arquivar");
        }
        return cancelada;
    }
    /** Cancelamento pedido por Lucas: somente a inscrição da própria conta. */
    public Inscricao cancelarDaConta(String usuario, String id, Long versao) {
        if (!usuario.equals(consultar(id).usuario())) throw ErroDominio.ausente();
        return cancelar(id, versao);
    }
    /** Inscrições feitas por uma conta. */
    public List<Inscricao> daConta(String usuario) { return listar().stream().filter(i -> usuario.equals(i.usuario())).toList(); }
    /** Inscrição confirmada da conta na oficina, se houver. */
    public Optional<Inscricao> confirmada(String usuario, String oficina) {
        return listar().stream().filter(i -> usuario.equals(i.usuario()) && oficina.equals(i.oficina()) && i.confirmada()).findFirst();
    }
    @Override
    public Inscricao editar(String id, Long versao, Function<Controle, Inscricao> fabrica) {
        throw ErroDominio.conflito("A inscrição não é editada. Para sair da oficina, cancele a inscrição.");
    }
    @Override
    public Inscricao transitar(String id, Long versao, String acao) {
        throw ErroDominio.conflito("A inscrição não é arquivada. Para liberar a vaga, cancele a inscrição.");
    }
    private void oficinaAberta(String id) {
        Oficina oficina = oficinas.buscar(id).orElseThrow(() -> ErroDominio.validacao("Oficina não encontrada. Escolha uma oficina do cadastro."));
        if (oficina.controle().estado() != Estado.ATIVO) throw ErroDominio.conflito("A oficina está arquivada.");
        if (oficina.realizada(LocalDateTime.now(relogio))) throw ErroDominio.conflito("Esta oficina já aconteceu.");
    }
    protected List<String> valoresPesquisa(Inscricao agregado) {
        return List.of(Objects.toString(agregado.nome(), ""), Objects.toString(agregado.email(), ""), Objects.toString(agregado.telefone(), ""),
            Objects.toString(agregado.profissao(), ""), Objects.toString(agregado.situacao(), ""));
    }
}
