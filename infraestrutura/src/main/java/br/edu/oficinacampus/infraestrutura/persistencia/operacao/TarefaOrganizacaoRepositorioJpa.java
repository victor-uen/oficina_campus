package br.edu.oficinacampus.infraestrutura.persistencia.operacao;

import br.edu.oficinacampus.dominio.operacao.*;
import br.edu.oficinacampus.infraestrutura.persistencia.RepositorioJpa;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;

@Repository
public class TarefaOrganizacaoRepositorioJpa extends RepositorioJpa<TarefaOrganizacao, TarefaOrganizacaoJpa> implements TarefaOrganizacaoRepositorio {
    public TarefaOrganizacaoRepositorioJpa() { super(TarefaOrganizacaoJpa.class, TarefaOrganizacaoJpa::new); }
    protected TarefaOrganizacao dominio(TarefaOrganizacaoJpa row) { return new TarefaOrganizacao(row.controle(), row.titulo, row.instrucoes, row.responsavel, row.situacao, row.oficina); }
    protected void preencher(TarefaOrganizacao agregado, TarefaOrganizacaoJpa row) {
        row.titulo = agregado.titulo();
        row.instrucoes = agregado.instrucoes();
        row.responsavel = agregado.responsavel();
        row.situacao = agregado.situacao();
        row.oficina = agregado.oficina();
    }
}
