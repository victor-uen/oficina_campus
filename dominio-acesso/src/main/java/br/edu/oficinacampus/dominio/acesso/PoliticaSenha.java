package br.edu.oficinacampus.dominio.acesso;

import br.edu.oficinacampus.dominio.compartilhado.ErroDominio;

/** Regras da senha escolhida pela pessoa, antes de ser codificada. */
public final class PoliticaSenha {
    public static final int MINIMO = 8, MAXIMO = 72;
    private PoliticaSenha() { }
    public static String exigir(String senha, String email) {
        if (senha == null || senha.isBlank()) throw ErroDominio.validacao("Informe a senha.");
        if (senha.length() < MINIMO || senha.length() > MAXIMO) throw ErroDominio.validacao("A senha deve ter de " + MINIMO + " a " + MAXIMO + " caracteres.");
        if (!senha.equals(senha.strip())) throw ErroDominio.validacao("A senha não pode começar nem terminar com espaço.");
        if (email != null && senha.equalsIgnoreCase(email.strip())) throw ErroDominio.validacao("A senha não pode ser igual ao e-mail.");
        if (senha.chars().noneMatch(Character::isLetter) || senha.chars().noneMatch(Character::isDigit)) throw ErroDominio.validacao("A senha deve ter letras e números.");
        return senha;
    }
}
