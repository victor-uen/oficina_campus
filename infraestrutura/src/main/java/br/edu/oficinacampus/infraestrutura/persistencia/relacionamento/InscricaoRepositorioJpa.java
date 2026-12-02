package br.edu.oficinacampus.infraestrutura.persistencia.relacionamento;

import br.edu.oficinacampus.dominio.relacionamento.*;
import br.edu.oficinacampus.infraestrutura.persistencia.RepositorioJpa;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;

@Repository
public class InscricaoRepositorioJpa extends RepositorioJpa<Inscricao, InscricaoJpa> implements InscricaoRepositorio {
    public InscricaoRepositorioJpa() { super(InscricaoJpa.class, InscricaoJpa::new); }
    protected Inscricao dominio(InscricaoJpa row) { return new Inscricao(row.controle(), row.nome, row.email, row.telefone, row.profissao, row.oficina, row.situacao, row.usuario, row.participante); }
    protected void preencher(Inscricao agregado, InscricaoJpa row) {
        row.nome = agregado.nome();
        row.email = agregado.email();
        row.telefone = agregado.telefone();
        row.profissao = agregado.profissao();
        row.oficina = agregado.oficina();
        row.situacao = agregado.situacao();
        row.usuario = agregado.usuario();
        row.participante = agregado.participante();
    }
}
