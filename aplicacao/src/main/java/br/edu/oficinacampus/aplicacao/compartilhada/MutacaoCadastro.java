package br.edu.oficinacampus.aplicacao.compartilhada;

import br.edu.oficinacampus.dominio.compartilhado.*;

/**
 * Padrão Template Method: <b>classe abstrata</b> com o algoritmo fixo de toda alteração de ficha.
 * {@link #executar} é o método-modelo ({@code final}, ninguém muda a ordem):
 * conferir a versão informada, buscar a ficha, {@link #transformar} e gravar.
 * Cada caso de uso (editar, mudar o estado, responder, cancelar) só implementa o passo variável
 * {@link #transformar}. Veja {@link ServicoCadastro}.
 */
public abstract class MutacaoCadastro<T extends Cadastro<T>> {
    private final Repositorio<T> repositorio;
    protected MutacaoCadastro(Repositorio<T> repositorio) { this.repositorio = repositorio; }
    /** Método-modelo: a sequência é sempre a mesma. */
    public final T executar(String id, Long versao) {
        if (versao == null || versao < 0) throw ErroDominio.validacao("Informe a versão atual da ficha.");
        T atual = repositorio.buscar(id).orElseThrow(ErroDominio::ausente);
        if (atual.controle().versao() != versao) throw ErroDominio.conflito("Esta ficha mudou. Recarregue e revise antes de salvar.");
        return repositorio.salvar(transformar(atual), false);
    }
    /** Passo variável: produz a nova versão da ficha a partir da atual. */
    protected abstract T transformar(T atual);
}
