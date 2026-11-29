package br.edu.oficinacampus.infraestrutura.persistencia.operacao;

import br.edu.oficinacampus.dominio.operacao.*;
import br.edu.oficinacampus.infraestrutura.persistencia.RepositorioJpa;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;

@Repository
public class PerguntaFrequenteRepositorioJpa extends RepositorioJpa<PerguntaFrequente, PerguntaFrequenteJpa> implements PerguntaFrequenteRepositorio {
    public PerguntaFrequenteRepositorioJpa() { super(PerguntaFrequenteJpa.class, PerguntaFrequenteJpa::new); }
    protected PerguntaFrequente dominio(PerguntaFrequenteJpa row) { return new PerguntaFrequente(row.controle(), row.pergunta, row.resposta, row.assunto); }
    protected void preencher(PerguntaFrequente agregado, PerguntaFrequenteJpa row) {
        row.pergunta = agregado.pergunta();
        row.resposta = agregado.resposta();
        row.assunto = agregado.assunto();
    }
}
