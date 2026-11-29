package br.edu.oficinacampus.dominio.acesso;

import br.edu.oficinacampus.dominio.compartilhado.Repositorio;
import java.util.Locale;
import java.util.Optional;

/** Contas de acesso; o e-mail identifica a conta no login. */
public interface UsuarioRepositorio extends Repositorio<Usuario> {
    default Optional<Usuario> buscarPorEmail(String email) {
        String procurado = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        return listar().stream().filter(u -> u.email().equals(procurado)).findFirst();
    }
}
