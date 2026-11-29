package br.edu.oficinacampus.dominio.operacao;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.List;
import java.util.Objects;

/** Raiz do agregado tarefa; guarda a identidade da oficina a que pertence. */
public record TarefaOrganizacao(Controle controle, String titulo, String instrucoes, String responsavel, String situacao, String oficina) implements Cadastro<TarefaOrganizacao>, VinculadoOficina {
    public TarefaOrganizacao {
        Objects.requireNonNull(controle);
        titulo = Validacao.texto("Título", titulo, 3, 100, true);
        instrucoes = Validacao.texto("Instruções", instrucoes, 0, 1000, false);
        responsavel = Validacao.texto("Responsável declarado", responsavel, 0, 100, false);
        situacao = Validacao.opcao("Situação", situacao, "Pendente", "Em andamento", "Concluída");
        oficina = Validacao.referencia("Oficina", oficina, true);
    }
    public TarefaOrganizacao comControle(Controle novo) { return new TarefaOrganizacao(novo, titulo, instrucoes, responsavel, situacao, oficina); }
}
