package br.edu.oficinacampus.aplicacao.operacao;

import br.edu.oficinacampus.dominio.operacao.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.dominio.compartilhado.PoliticaCiclo;
import br.edu.oficinacampus.dominio.cadastros.OficinaRepositorio;
import br.edu.oficinacampus.aplicacao.compartilhada.ServicoVinculadoOficina;
import java.util.List;
import java.util.Objects;

/** Tarefas: cada ficha pertence a uma oficina ativa. */
public final class TarefaOrganizacaoServico extends ServicoVinculadoOficina<TarefaOrganizacao> {
    public TarefaOrganizacaoServico(TarefaOrganizacaoRepositorio repositorio, Eventos eventos, OficinaRepositorio oficinas) {
        super(repositorio, eventos, "tarefas", new PoliticaCiclo.Operacao(), oficinas);
    }
    protected List<String> valoresPesquisa(TarefaOrganizacao agregado) {
        return List.of(Objects.toString(agregado.titulo(), ""), Objects.toString(agregado.instrucoes(), ""), Objects.toString(agregado.responsavel(), ""), Objects.toString(agregado.situacao(), ""));
    }
}
