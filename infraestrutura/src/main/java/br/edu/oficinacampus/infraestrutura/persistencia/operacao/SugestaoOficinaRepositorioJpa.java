package br.edu.oficinacampus.infraestrutura.persistencia.operacao;

import br.edu.oficinacampus.dominio.operacao.*;
import br.edu.oficinacampus.infraestrutura.persistencia.RepositorioJpa;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;

@Repository
public class SugestaoOficinaRepositorioJpa extends RepositorioJpa<SugestaoOficina, SugestaoOficinaJpa> implements SugestaoOficinaRepositorio {
    public SugestaoOficinaRepositorioJpa() { super(SugestaoOficinaJpa.class, SugestaoOficinaJpa::new); }
    protected SugestaoOficina dominio(SugestaoOficinaJpa row) { return new SugestaoOficina(row.controle(), row.titulo, row.descricao, row.justificativa, row.publico, row.situacao, row.resposta, row.usuario); }
    protected void preencher(SugestaoOficina agregado, SugestaoOficinaJpa row) {
        row.titulo = agregado.titulo();
        row.descricao = agregado.descricao();
        row.justificativa = agregado.justificativa();
        row.publico = agregado.publico();
        row.situacao = agregado.situacao();
        row.resposta = agregado.resposta();
        row.usuario = agregado.usuario();
    }
}
