package br.edu.oficinacampus.dominio.compartilhado;

/**
 * Padrão Strategy: <b>estratégia</b> do ciclo de vida de uma ficha (estado inicial, se pode editar
 * e quais mudanças de estado são permitidas).
 * As <b>estratégias concretas</b> são {@link Padrao} (ativo e arquivado), {@link Operacao} (edita mesmo
 * arquivada) e {@link Conteudo} (oculto, visível e arquivado). O <b>contexto</b> é o
 * {@code ServicoCadastro}: cada serviço escolhe a sua estratégia ao ser criado e o fluxo comum não muda.
 */
public interface PoliticaCiclo {
    Estado inicial();
    boolean podeEditar(Estado estado);
    Estado transitar(Estado estado, String acao);
    /** Estratégia concreta das fichas comuns: ativa ou arquivada. */
    class Padrao implements PoliticaCiclo {
        public Estado inicial() { return Estado.ATIVO; }
        public boolean podeEditar(Estado estado) { return estado != Estado.ARQUIVADO; }
        public Estado transitar(Estado estado, String acao) {
            if ("arquivar".equals(acao) && estado != Estado.ARQUIVADO) return Estado.ARQUIVADO;
            if ("restaurar".equals(acao) && estado == Estado.ARQUIVADO) return inicial();
            throw ErroDominio.conflito("A ação não é permitida no estado atual.");
        }
    }
    /** Estratégia concreta de tarefas e ocorrências: continuam editáveis depois de arquivadas. */
    class Operacao extends Padrao {
        public boolean podeEditar(Estado estado) { return true; }
    }
    /** Estratégia concreta dos conteúdos: começam ocultos e podem ser publicados ou ocultados. */
    class Conteudo extends Padrao {
        public Estado inicial() { return Estado.OCULTO; }
        public Estado transitar(Estado estado, String acao) {
            if ("publicar".equals(acao) && estado == Estado.OCULTO) return Estado.VISIVEL;
            if ("ocultar".equals(acao) && estado == Estado.VISIVEL) return Estado.OCULTO;
            return super.transitar(estado, acao);
        }
    }
}
