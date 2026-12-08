package br.edu.oficinacampus.aplicacao.compartilhada;

/**
 * Padrão Observer: papel de <b>observador</b>.
 * Quem quer saber das alterações confirmadas implementa esta interface e se inscreve em {@link Eventos}.
 * Exemplo: {@link Historico}.
 */
@FunctionalInterface
public interface ObservadorAlteracao {
    void notificar(Alteracao alteracao);
}
