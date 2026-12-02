package br.edu.oficinacampus.apresentacao.cadastros;

import br.edu.oficinacampus.aplicacao.cadastros.*;
import br.edu.oficinacampus.apresentacao.compartilhada.ControladorCadastro.Saida;
import br.edu.oficinacampus.dominio.cadastros.*;
import br.edu.oficinacampus.dominio.compartilhado.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** Portal da comunidade: oficinas ativas para consulta, sem o link da reunião. */
@RestController
@RequestMapping("/api/public")
public class ComunidadeCadastrosControlador {
    private final OficinaServico oficinas;
    private final EspacoServico espacos;
    private final InstrutorServico instrutores;
    public ComunidadeCadastrosControlador(OficinaServico oficinas, EspacoServico espacos, InstrutorServico instrutores) {
        this.oficinas = oficinas; this.espacos = espacos; this.instrutores = instrutores;
    }
    @GetMapping("/oficinas")
    public List<Saida<OficinaPortal>> oficinasAtivas() {
        return oficinas.listar().stream().filter(o -> o.controle().estado() == Estado.ATIVO).map(o -> exibir(o, false)).toList();
    }
    /** Oficina no formato do portal; {@code comLink} é verdadeiro só no menu da oficina de quem está inscrito. */
    public Saida<OficinaPortal> exibir(Oficina o, boolean comLink) {
        String local = o.usaEspaco() ? nomeDoEspaco(o.espaco()) : "Online";
        List<String> nomes = o.instrutores().stream().map(this::nomeDoInstrutor).toList();
        String link = comLink && !o.link().isEmpty() ? o.link() : null;
        Controle c = o.controle();
        return new Saida<>(c.id(), "oficinas", new OficinaPortal(o.titulo(), o.apresentacao(), o.modalidade(), o.duracao(), o.limite(), o.data(), local, nomes, link),
            c.estado().name(), c.versao(), c.criadoEm(), c.atualizadoEm());
    }
    public Oficina oficina(String id) { return oficinas.consultar(id); }
    private String nomeDoEspaco(String id) {
        try { Espaco e = espacos.consultar(id); return e.nome() + " · " + e.localizacao(); } catch (ErroDominio e) { return "Local a confirmar"; }
    }
    private String nomeDoInstrutor(String id) {
        try { return instrutores.consultar(id).nome(); } catch (ErroDominio e) { return "Instrutor a confirmar"; }
    }
}
