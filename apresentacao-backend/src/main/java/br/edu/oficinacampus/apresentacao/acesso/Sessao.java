package br.edu.oficinacampus.apresentacao.acesso;

import br.edu.oficinacampus.dominio.acesso.Usuario;

/**
 * Quem está usando a interface. {@code perfil} escolhe as telas (organizacao, apoio ou comunidade);
 * telefone e profissão aparecem para Lucas no formulário de interesse.
 */
public record Sessao(boolean autenticado, String id, String nome, String email, String papel, String perfil, String instrutor,
                     String telefone, String profissao, boolean trocarSenha) {
    public static Sessao anonima() { return new Sessao(false, null, null, null, null, null, null, null, null, false); }
    public static Sessao de(Usuario u) {
        return new Sessao(true, u.controle().id(), u.nome(), u.email(), u.papel(), ContaAtual.perfil(u), u.instrutor(), u.telefone(), u.profissao(), u.trocarSenha());
    }
}
