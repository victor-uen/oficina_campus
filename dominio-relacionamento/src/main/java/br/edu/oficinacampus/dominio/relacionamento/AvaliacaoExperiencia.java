package br.edu.oficinacampus.dominio.relacionamento;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.List;
import java.util.Objects;

/**
 * Raiz do agregado avaliação; só é aceita depois que a oficina acontece (regra da aplicação).
 * {@code usuario} indica a conta da comunidade que avaliou pelo portal; fica vazio quando a
 * organização registra a avaliação.
 */
public record AvaliacaoExperiencia(Controle controle, Integer nota, String aspecto, String comentario, String nome, String oficina, String usuario) implements Cadastro<AvaliacaoExperiencia>, VinculadoOficina {
    public AvaliacaoExperiencia {
        Objects.requireNonNull(controle);
        nota = Validacao.inteiro("Nota", nota, 1, 5, true);
        aspecto = Validacao.opcao("Aspecto", aspecto, "Conteúdo da oficina", "Condução do instrutor", "Organização e espaço");
        comentario = Validacao.texto("Comentário", comentario, 5, 500, true);
        nome = Validacao.texto("Nome opcional", nome, 2, 100, false);
        oficina = Validacao.referencia("Oficina", oficina, true);
        usuario = Validacao.referencia("Conta", usuario, false);
    }
    public AvaliacaoExperiencia(Controle controle, Integer nota, String aspecto, String comentario, String nome, String oficina) {
        this(controle, nota, aspecto, comentario, nome, oficina, "");
    }
    public AvaliacaoExperiencia comUsuario(String conta) { return new AvaliacaoExperiencia(controle, nota, aspecto, comentario, nome, oficina, conta); }
    public AvaliacaoExperiencia comControle(Controle novo) { return new AvaliacaoExperiencia(novo, nota, aspecto, comentario, nome, oficina, usuario); }
}
