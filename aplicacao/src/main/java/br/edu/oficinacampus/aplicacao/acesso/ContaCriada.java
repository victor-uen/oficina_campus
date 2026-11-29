package br.edu.oficinacampus.aplicacao.acesso;

import br.edu.oficinacampus.dominio.acesso.Usuario;

/** Conta criada ou com senha redefinida pela organização, com a senha provisória gerada (mostrada uma única vez). */
public record ContaCriada(Usuario usuario, String senhaProvisoria) { }
