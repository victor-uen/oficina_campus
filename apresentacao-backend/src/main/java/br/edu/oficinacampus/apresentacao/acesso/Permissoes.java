package br.edu.oficinacampus.apresentacao.acesso;

import br.edu.oficinacampus.apresentacao.metadados.CatalogoFormularios;
import br.edu.oficinacampus.apresentacao.metadados.Formulario;
import org.springframework.stereotype.Component;
import java.util.Set;

/**
 * Quem consulta e quem altera cada tela de /api/registros. A mesma regra é usada pela interface
 * (perfis dos formulários): Marina altera tudo; Beatriz consulta tudo, menos as contas, e altera as fichas
 * do perfil Apoio dentro das oficinas.
 */
@Component
public class Permissoes {
    /** Telas que Beatriz consulta, mas não altera, mesmo aparecendo no perfil Apoio. */
    static final Set<String> SOMENTE_ORGANIZACAO_ALTERA = Set.of("oficinas", "inscricoes", "atendimentos", "sugestoes", "usuarios");
    private final CatalogoFormularios catalogo;
    public Permissoes(CatalogoFormularios catalogo) { this.catalogo = catalogo; }
    public boolean podeConsultar(String perfil, String modulo) {
        if ("organizacao".equals(perfil)) return true;
        return "apoio".equals(perfil) && !"usuarios".equals(modulo);
    }
    public boolean podeAlterar(String perfil, String modulo) {
        if ("organizacao".equals(perfil)) return true;
        if (!"apoio".equals(perfil) || SOMENTE_ORGANIZACAO_ALTERA.contains(modulo)) return false;
        return catalogo.todos().stream().filter(f -> f.id().equals(modulo)).findFirst().map(Formulario::profiles).map(p -> p.contains("apoio")).orElse(false);
    }
}
