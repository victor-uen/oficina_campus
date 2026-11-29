package br.edu.oficinacampus.apresentacao.operacao;

/** Contrato HTTP tipado; as invariantes são impostas pelo agregado. */
public record OcorrenciaOperacionalFormulario(String titulo, String descricao, String local, String situacao, String oficina) { }
