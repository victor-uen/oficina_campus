package br.edu.oficinacampus.aplicacao.compartilhada;

import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Padrão Observer: papel de <b>sujeito</b>.
 * Guarda a lista de observadores e avisa todos a cada alteração confirmada. Quem publica
 * ({@link RepositorioObservavel}) não conhece os observadores: novos observadores entram
 * sem mudar os serviços. A lista é segura para várias requisições ao mesmo tempo.
 */
public final class Eventos {
    private final CopyOnWriteArrayList<ObservadorAlteracao> observadores = new CopyOnWriteArrayList<>();
    public void observar(ObservadorAlteracao observador) { observadores.add(observador); }
    public void publicar(Alteracao alteracao) { observadores.forEach(o -> o.notificar(alteracao)); }
}
