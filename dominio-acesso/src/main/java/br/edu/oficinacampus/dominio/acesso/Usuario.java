package br.edu.oficinacampus.dominio.acesso;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.Locale;
import java.util.Objects;

/**
 * Raiz do agregado conta de acesso. A senha nunca fica em texto: o agregado guarda apenas
 * o resultado da codificação feita pela aplicação. Contas de apoio podem ser ligadas a um
 * instrutor do cadastro; contas da comunidade guardam telefone e profissão, usados nas
 * manifestações de interesse.
 */
public record Usuario(Controle controle, String nome, String email, String papel, String instrutor, String telefone, String profissao,
                      String senha, boolean trocarSenha) implements Cadastro<Usuario> {
    public static final String ORGANIZACAO = "Organização", APOIO = "Apoio", COMUNIDADE = "Comunidade";
    public Usuario {
        Objects.requireNonNull(controle);
        nome = Validacao.texto("Nome", nome, 2, 100, true);
        email = Validacao.email("E-mail", email).toLowerCase(Locale.ROOT);
        papel = Validacao.opcao("Papel", papel, ORGANIZACAO, APOIO, COMUNIDADE);
        instrutor = Validacao.referencia("Instrutor", instrutor, false);
        boolean comunidade = COMUNIDADE.equals(papel);
        telefone = Validacao.telefone("Telefone", telefone, comunidade);
        profissao = Validacao.texto("Profissão", profissao, 2, 100, comunidade);
        if (!instrutor.isEmpty() && !APOIO.equals(papel)) throw ErroDominio.validacao("Somente contas de apoio são ligadas a um instrutor.");
        if (senha == null || senha.isBlank()) throw ErroDominio.validacao("A conta precisa de uma senha.");
    }
    public boolean ativa() { return controle.estado() == Estado.ATIVO; }
    public boolean daComunidade() { return COMUNIDADE.equals(papel); }
    public Usuario comSenha(String codificada, boolean trocar) { return new Usuario(controle, nome, email, papel, instrutor, telefone, profissao, codificada, trocar); }
    public Usuario comControle(Controle novo) { return new Usuario(novo, nome, email, papel, instrutor, telefone, profissao, senha, trocarSenha); }
}
