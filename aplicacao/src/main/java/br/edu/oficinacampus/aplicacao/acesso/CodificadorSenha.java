package br.edu.oficinacampus.aplicacao.acesso;

/** Porta para codificar e conferir senhas; a infraestrutura implementa com o Spring Security. */
public interface CodificadorSenha {
    String codificar(String senha);
    boolean confere(String senha, String codificada);
}
