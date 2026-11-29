package br.edu.oficinacampus.apresentacao.acesso;

/** Contrato HTTP das contas de acesso. A senha nunca entra nem sai por aqui. */
public record UsuarioFormulario(String nome, String email, String papel, String instrutor, String telefone, String profissao) { }
