package br.edu.oficinacampus.aplicacao.operacao;

import br.edu.oficinacampus.dominio.operacao.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.dominio.compartilhado.PoliticaCiclo;
import java.util.List;
import java.util.Objects;

/** Perguntas frequentes: cadastro sem vínculo com outros agregados. */
public final class PerguntaFrequenteServico extends ServicoCadastro<PerguntaFrequente> {
    public PerguntaFrequenteServico(PerguntaFrequenteRepositorio repositorio, Eventos eventos) {
        super(repositorio, eventos, "faq", new PoliticaCiclo.Conteudo());
    }
    protected List<String> valoresPesquisa(PerguntaFrequente agregado) {
        return List.of(Objects.toString(agregado.pergunta(), ""), Objects.toString(agregado.resposta(), ""), Objects.toString(agregado.assunto(), ""));
    }
}
