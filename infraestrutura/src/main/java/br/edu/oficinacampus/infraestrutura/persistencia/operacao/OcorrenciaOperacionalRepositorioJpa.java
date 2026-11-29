package br.edu.oficinacampus.infraestrutura.persistencia.operacao;

import br.edu.oficinacampus.dominio.operacao.*;
import br.edu.oficinacampus.infraestrutura.persistencia.RepositorioJpa;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;

@Repository
public class OcorrenciaOperacionalRepositorioJpa extends RepositorioJpa<OcorrenciaOperacional, OcorrenciaOperacionalJpa> implements OcorrenciaOperacionalRepositorio {
    public OcorrenciaOperacionalRepositorioJpa() { super(OcorrenciaOperacionalJpa.class, OcorrenciaOperacionalJpa::new); }
    protected OcorrenciaOperacional dominio(OcorrenciaOperacionalJpa row) { return new OcorrenciaOperacional(row.controle(), row.titulo, row.descricao, row.local, row.situacao, row.oficina); }
    protected void preencher(OcorrenciaOperacional agregado, OcorrenciaOperacionalJpa row) {
        row.titulo = agregado.titulo();
        row.descricao = agregado.descricao();
        row.local = agregado.local();
        row.situacao = agregado.situacao();
        row.oficina = agregado.oficina();
    }
}
