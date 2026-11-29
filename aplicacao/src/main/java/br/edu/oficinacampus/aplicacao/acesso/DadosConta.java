package br.edu.oficinacampus.aplicacao.acesso;

/** Dados de uma conta informados por quem a cria ou edita; a senha é tratada à parte. */
public record DadosConta(String nome, String email, String papel, String instrutor, String telefone, String profissao) { }
