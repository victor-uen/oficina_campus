package br.edu.oficinacampus.apresentacao.relacionamento;

/** Contrato HTTP tipado; as invariantes são impostas pelo agregado. {@code situacao} e {@code resposta} são definidas pela organização. */
public record SolicitacaoAtendimentoFormulario(String assunto, String descricao, String categoria, String situacao, String resposta) { }
