package br.edu.oficinacampus.apresentacao.operacao;

import br.edu.oficinacampus.dominio.operacao.PerguntaFrequente;
import br.edu.oficinacampus.aplicacao.operacao.PerguntaFrequenteServico;
import br.edu.oficinacampus.dominio.compartilhado.Controle;
import br.edu.oficinacampus.apresentacao.compartilhada.ControladorCadastro;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/registros/faq")
public class PerguntaFrequenteControlador extends ControladorCadastro<PerguntaFrequente, PerguntaFrequenteFormulario> {
    public PerguntaFrequenteControlador(PerguntaFrequenteServico servico) { super("faq", servico); }
    protected PerguntaFrequente agregado(PerguntaFrequenteFormulario dados, Controle controle) {
        return new PerguntaFrequente(controle, dados.pergunta(), dados.resposta(), dados.assunto());
    }
    protected PerguntaFrequenteFormulario formulario(PerguntaFrequente agregado) { return new PerguntaFrequenteFormulario(agregado.pergunta(), agregado.resposta(), agregado.assunto()); }
}
