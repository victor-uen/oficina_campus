package br.edu.oficinacampus.apresentacao.acesso;

/** Falta de sessão ou de permissão detectada dentro de um controlador; vira HTTP 401. */
public class AcessoNegado extends RuntimeException {
    public AcessoNegado(String mensagem) { super(mensagem); }
}
