package br.edu.oficinacampus.aplicacao.operacao;

import br.edu.oficinacampus.dominio.operacao.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.dominio.compartilhado.PoliticaCiclo;
import br.edu.oficinacampus.dominio.cadastros.OficinaRepositorio;
import br.edu.oficinacampus.aplicacao.compartilhada.ServicoVinculadoOficina;
import java.util.List;
import java.util.Objects;

/** Ocorrências: cada ficha pertence a uma oficina ativa. */
public final class OcorrenciaOperacionalServico extends ServicoVinculadoOficina<OcorrenciaOperacional> {
    public OcorrenciaOperacionalServico(OcorrenciaOperacionalRepositorio repositorio, Eventos eventos, OficinaRepositorio oficinas) {
        super(repositorio, eventos, "ocorrencias", new PoliticaCiclo.Operacao(), oficinas);
    }
    protected List<String> valoresPesquisa(OcorrenciaOperacional agregado) {
        return List.of(Objects.toString(agregado.titulo(), ""), Objects.toString(agregado.descricao(), ""), Objects.toString(agregado.local(), ""), Objects.toString(agregado.situacao(), ""));
    }
}
