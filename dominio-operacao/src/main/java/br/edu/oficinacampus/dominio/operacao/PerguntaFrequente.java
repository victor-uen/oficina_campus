package br.edu.oficinacampus.dominio.operacao;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.List;
import java.util.Objects;

/** Raiz do agregado pergunta frequente; valida seus próprios valores sem consultar outros cadastros. */
public record PerguntaFrequente(Controle controle, String pergunta, String resposta, String assunto) implements Cadastro<PerguntaFrequente> {
    public PerguntaFrequente {
        Objects.requireNonNull(controle);
        pergunta = Validacao.texto("Pergunta", pergunta, 5, 200, true);
        resposta = Validacao.texto("Resposta", resposta, 5, 2000, true);
        assunto = Validacao.texto("Assunto", assunto, 0, 50, false);
    }
    public PerguntaFrequente comControle(Controle novo) { return new PerguntaFrequente(novo, pergunta, resposta, assunto); }
}
