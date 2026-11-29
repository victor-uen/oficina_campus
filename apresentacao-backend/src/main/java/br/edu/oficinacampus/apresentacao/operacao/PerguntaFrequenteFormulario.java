package br.edu.oficinacampus.apresentacao.operacao;

/** Contrato HTTP tipado; as invariantes são impostas pelo agregado. */
public record PerguntaFrequenteFormulario(String pergunta, String resposta, String assunto) { }
