package br.edu.oficinacampus.dominio.operacao;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.List;
import java.util.Objects;

/**
 * Raiz do agregado sugestão. Lucas envia pelo portal (fica "Recebida"); a organização responde
 * com a situação "Em análise", "Aprovada" ou "Não aprovada". {@code usuario} indica a conta que enviou.
 */
public record SugestaoOficina(Controle controle, String titulo, String descricao, String justificativa, String publico, String situacao, String resposta, String usuario) implements Cadastro<SugestaoOficina> {
    public static final String RECEBIDA = "Recebida", EM_ANALISE = "Em análise", APROVADA = "Aprovada", NAO_APROVADA = "Não aprovada";
    public SugestaoOficina {
        Objects.requireNonNull(controle);
        titulo = Validacao.linha("Título", titulo, 5, 100, true);
        descricao = Validacao.texto("Descrição", descricao, 10, 500, true);
        justificativa = Validacao.texto("Justificativa", justificativa, 10, 500, true);
        publico = Validacao.opcao("Público pretendido", publico, "Iniciantes", "Intermediários", "Público geral");
        situacao = situacao == null || situacao.isBlank() ? RECEBIDA : Validacao.opcao("Situação", situacao, RECEBIDA, EM_ANALISE, APROVADA, NAO_APROVADA);
        resposta = Validacao.texto("Resposta", resposta, 5, 1000, false);
        usuario = Validacao.referencia("Conta", usuario, false);
    }
    public SugestaoOficina(Controle controle, String titulo, String descricao, String justificativa, String publico) {
        this(controle, titulo, descricao, justificativa, publico, RECEBIDA, "", "");
    }
    /** Resposta da organização: a resposta é obrigatória e a situação deixa de ser "Recebida". */
    public SugestaoOficina responder(String novaSituacao, String texto) {
        String s = Validacao.opcao("Situação", novaSituacao, EM_ANALISE, APROVADA, NAO_APROVADA);
        return new SugestaoOficina(controle, titulo, descricao, justificativa, publico, s, Validacao.texto("Resposta", texto, 5, 1000, true), usuario);
    }
    public SugestaoOficina comUsuario(String conta) { return new SugestaoOficina(controle, titulo, descricao, justificativa, publico, situacao, resposta, conta); }
    public SugestaoOficina comControle(Controle novo) { return new SugestaoOficina(novo, titulo, descricao, justificativa, publico, situacao, resposta, usuario); }
}
