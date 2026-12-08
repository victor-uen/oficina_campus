package br.edu.oficinacampus.aplicacao.compartilhada;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Padrão Proxy: <b>proxy de cache</b> de {@link Repositorio}.
 * Fica no lugar do repositório real (o adaptador JPA), com a mesma interface, e controla o acesso a ele:
 * a primeira consulta lê do banco e guarda a lista em memória; as seguintes são respondidas da memória.
 * Toda gravação passa pelo proxy, vai para o banco e descarta a cópia, então a próxima consulta lê de novo.
 *
 * <p>Diferente do Decorator ({@link RepositorioObservavel}), o proxy não acrescenta um comportamento novo:
 * ele decide <i>quando</i> o objeto real é chamado. Os métodos são {@code synchronized} para que uma leitura
 * nunca guarde uma cópia antiga depois de uma gravação. Vale para um único servidor, como o resto do sistema.
 */
public class RepositorioEmCache<T extends Cadastro<T>> implements Repositorio<T> {
    private final Repositorio<T> real;
    private Map<String, T> copia;
    public RepositorioEmCache(Repositorio<T> real) { this.real = real; }
    @Override
    public synchronized Optional<T> buscar(String id) { return Optional.ofNullable(carregar().get(id)); }
    @Override
    public synchronized List<T> listar() { return List.copyOf(carregar().values()); }
    @Override
    public synchronized T salvar(T agregado, boolean novo) {
        try { return real.salvar(agregado, novo); }
        finally { copia = null; }
    }
    /** Lê do repositório real só quando não há cópia válida. */
    private Map<String, T> carregar() {
        if (copia == null) {
            Map<String, T> lida = new LinkedHashMap<>();
            for (T item : real.listar()) lida.put(item.controle().id(), item);
            copia = lida;
        }
        return copia;
    }
}
