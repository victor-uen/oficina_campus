package br.edu.oficinacampus.dominio.relacionamento;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.List;
import java.util.Objects;

/**
 * Raiz do agregado atendimento. Lucas envia pelo portal (fica "Aberto"); a organização responde
 * ("Respondido") e encerra ("Encerrado"). {@code usuario} indica a conta que enviou.
 */
public record SolicitacaoAtendimento(Controle controle, String assunto, String descricao, String categoria, String situacao, String resposta, String usuario) implements Cadastro<SolicitacaoAtendimento> {
    public static final String ABERTO = "Aberto", RESPONDIDO = "Respondido", ENCERRADO = "Encerrado";
    public SolicitacaoAtendimento {
        Objects.requireNonNull(controle);
        assunto = Validacao.texto("Assunto", assunto, 5, 120, true);
        descricao = Validacao.texto("Descrição", descricao, 10, 1000, true);
        categoria = Validacao.opcao("Categoria", categoria, "Dúvida", "Problema no portal", "Outro");
        situacao = situacao == null || situacao.isBlank() ? ABERTO : Validacao.opcao("Situação", situacao, ABERTO, RESPONDIDO, ENCERRADO);
        resposta = Validacao.texto("Resposta", resposta, 5, 1000, false);
        usuario = Validacao.referencia("Conta", usuario, false);
    }
    public SolicitacaoAtendimento(Controle controle, String assunto, String descricao, String categoria) {
        this(controle, assunto, descricao, categoria, ABERTO, "", "");
    }
    /** Resposta da organização: a situação passa a "Respondido" ou "Encerrado" e a resposta é obrigatória. */
    public SolicitacaoAtendimento responder(String novaSituacao, String texto) {
        String s = Validacao.opcao("Situação", novaSituacao, RESPONDIDO, ENCERRADO);
        return new SolicitacaoAtendimento(controle, assunto, descricao, categoria, s, Validacao.texto("Resposta", texto, 5, 1000, true), usuario);
    }
    public SolicitacaoAtendimento comUsuario(String conta) { return new SolicitacaoAtendimento(controle, assunto, descricao, categoria, situacao, resposta, conta); }
    public SolicitacaoAtendimento comControle(Controle novo) { return new SolicitacaoAtendimento(novo, assunto, descricao, categoria, situacao, resposta, usuario); }
}
