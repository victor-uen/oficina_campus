package br.edu.oficinacampus.dominio.relacionamento;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.Objects;

/**
 * Raiz do agregado inscrição. Lucas se inscreve pelo portal com a própria conta: os contatos vêm da conta
 * e a vaga é garantida na hora, porque a inscrição cria o participante da oficina.
 * Uma inscrição confirmada pode ser cancelada por Lucas ou pela organização; cancelar libera a vaga.
 * {@code usuario} guarda a identidade da conta; {@code participante}, a ficha de participante criada pela inscrição.
 */
public record Inscricao(Controle controle, String nome, String email, String telefone, String profissao, String oficina, String situacao, String usuario, String participante) implements Cadastro<Inscricao>, VinculadoOficina {
    public static final String CONFIRMADA = "Confirmada", CANCELADA = "Cancelada";
    public Inscricao {
        Objects.requireNonNull(controle);
        nome = Validacao.texto("Nome", nome, 2, 100, true);
        email = Validacao.email("E-mail", email);
        telefone = Validacao.telefone("Telefone", telefone, true);
        profissao = Validacao.texto("Profissão", profissao, 2, 100, true);
        oficina = Validacao.referencia("Oficina", oficina, true);
        situacao = situacao == null || situacao.isBlank() ? CONFIRMADA : Validacao.opcao("Situação", situacao, CONFIRMADA, CANCELADA);
        usuario = Validacao.referencia("Conta", usuario, false);
        participante = Validacao.referencia("Participante", participante, false);
    }
    public Inscricao(Controle controle, String nome, String email, String telefone, String profissao, String oficina, String situacao) {
        this(controle, nome, email, telefone, profissao, oficina, situacao, "", "");
    }
    public boolean confirmada() { return CONFIRMADA.equals(situacao); }
    /** A mesma inscrição, ligada à conta que se inscreveu e ao participante criado para ela. */
    public Inscricao comVinculos(String conta, String ficha) { return new Inscricao(controle, nome, email, telefone, profissao, oficina, situacao, conta, ficha); }
    /** A inscrição cancelada, com uma nova versão. */
    public Inscricao cancelada() { return new Inscricao(controle.atualizar(controle.estado()), nome, email, telefone, profissao, oficina, CANCELADA, usuario, participante); }
    public Inscricao comControle(Controle novo) { return new Inscricao(novo, nome, email, telefone, profissao, oficina, situacao, usuario, participante); }
}
