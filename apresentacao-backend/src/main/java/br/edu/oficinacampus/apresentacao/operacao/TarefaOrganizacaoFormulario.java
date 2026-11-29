package br.edu.oficinacampus.apresentacao.operacao;

/** Contrato HTTP tipado; as invariantes são impostas pelo agregado. */
public record TarefaOrganizacaoFormulario(String titulo, String instrucoes, String responsavel, String situacao, String oficina) { }
