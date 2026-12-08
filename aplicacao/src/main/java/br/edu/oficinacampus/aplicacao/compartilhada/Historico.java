package br.edu.oficinacampus.aplicacao.compartilhada;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Histórico da execução, limitado às 100 alterações mais recentes; não é auditoria durável.
 *
 * <p>Padrão Observer: é um <b>observador concreto</b> de {@link Eventos}; cada alteração confirmada chega em {@link #notificar}.
 *
 * <p>Padrão Iterator: é um <b>agregado iterável</b>. Quem percorre o histórico usa o {@link Percurso}
 * (do mais recente para o mais antigo) e não conhece a estrutura interna ({@code ArrayDeque}).
 * O percurso trabalha sobre uma cópia, então novas alterações durante o percurso não o afetam.
 */
public final class Historico implements ObservadorAlteracao, Iterable<Alteracao> {
    private static final int LIMITE = 100;
    private final Deque<Alteracao> alteracoes = new ArrayDeque<>();
    @Override
    public synchronized void notificar(Alteracao alteracao) {
        alteracoes.addFirst(alteracao);
        while (alteracoes.size() > LIMITE) alteracoes.removeLast();
    }
    /** Padrão Iterator: cria o iterador sobre uma cópia do histórico. */
    @Override
    public synchronized Iterator<Alteracao> iterator() { return new Percurso(alteracoes.toArray(new Alteracao[0])); }
    /** Lista do mais recente para o mais antigo, montada com o próprio iterador. */
    public List<Alteracao> listar() {
        List<Alteracao> lista = new ArrayList<>();
        for (Alteracao alteracao : this) lista.add(alteracao);
        return List.copyOf(lista);
    }
    /** Padrão Iterator: <b>iterador concreto</b>. Sabe onde está e qual é o próximo item. */
    static final class Percurso implements Iterator<Alteracao> {
        private final Alteracao[] itens;
        private int posicao;
        Percurso(Alteracao[] itens) { this.itens = itens; }
        @Override public boolean hasNext() { return posicao < itens.length; }
        @Override public Alteracao next() {
            if (!hasNext()) throw new NoSuchElementException("O histórico já foi percorrido até o fim.");
            return itens[posicao++];
        }
    }
}
