package br.edu.oficinacampus.apresentacao.operacao;

import br.edu.oficinacampus.dominio.operacao.TarefaOrganizacao;
import br.edu.oficinacampus.aplicacao.operacao.TarefaOrganizacaoServico;
import br.edu.oficinacampus.dominio.compartilhado.Controle;
import br.edu.oficinacampus.apresentacao.compartilhada.ControladorCadastro;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/registros/tarefas")
public class TarefaOrganizacaoControlador extends ControladorCadastro<TarefaOrganizacao, TarefaOrganizacaoFormulario> {
    public TarefaOrganizacaoControlador(TarefaOrganizacaoServico servico) { super("tarefas", servico); }
    protected TarefaOrganizacao agregado(TarefaOrganizacaoFormulario dados, Controle controle) {
        return new TarefaOrganizacao(controle, dados.titulo(), dados.instrucoes(), dados.responsavel(), dados.situacao(), dados.oficina());
    }
    protected TarefaOrganizacaoFormulario formulario(TarefaOrganizacao agregado) { return new TarefaOrganizacaoFormulario(agregado.titulo(), agregado.instrucoes(), agregado.responsavel(), agregado.situacao(), agregado.oficina()); }
}
