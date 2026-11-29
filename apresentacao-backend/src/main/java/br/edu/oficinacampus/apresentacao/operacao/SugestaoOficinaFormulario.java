package br.edu.oficinacampus.apresentacao.operacao;

/** Contrato HTTP tipado; as invariantes são impostas pelo agregado. {@code situacao} e {@code resposta} são definidas pela organização. */
public record SugestaoOficinaFormulario(String titulo, String descricao, String justificativa, String publico, String situacao, String resposta) { }
