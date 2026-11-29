package br.edu.oficinacampus.dominio.operacao;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.List;
import java.util.Objects;

/** Raiz do agregado ocorrência; guarda a identidade da oficina a que pertence. */
public record OcorrenciaOperacional(Controle controle, String titulo, String descricao, String local, String situacao, String oficina) implements Cadastro<OcorrenciaOperacional>, VinculadoOficina {
    public OcorrenciaOperacional {
        Objects.requireNonNull(controle);
        titulo = Validacao.texto("Título", titulo, 3, 100, true);
        descricao = Validacao.texto("Descrição", descricao, 1, 1000, true);
        local = Validacao.texto("Local declarado", local, 0, 150, false);
        situacao = Validacao.opcao("Situação", situacao, "Aberta", "Em atendimento", "Resolvida");
        oficina = Validacao.referencia("Oficina", oficina, true);
    }
    public OcorrenciaOperacional comControle(Controle novo) { return new OcorrenciaOperacional(novo, titulo, descricao, local, situacao, oficina); }
}
