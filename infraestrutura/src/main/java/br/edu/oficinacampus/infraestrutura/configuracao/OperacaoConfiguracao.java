package br.edu.oficinacampus.infraestrutura.configuracao;

import br.edu.oficinacampus.dominio.operacao.*;
import br.edu.oficinacampus.aplicacao.operacao.*;
import br.edu.oficinacampus.aplicacao.compartilhada.Eventos;
import br.edu.oficinacampus.dominio.cadastros.OficinaRepositorio;
import org.springframework.context.annotation.*;

/** Monta os serviços do contexto Operação. */
@Configuration
public class OperacaoConfiguracao {
    @Bean public TarefaOrganizacaoServico tarefasServico(TarefaOrganizacaoRepositorio repositorio, Eventos eventos, OficinaRepositorio oficinas) { return new TarefaOrganizacaoServico(repositorio, eventos, oficinas); }
    @Bean public OcorrenciaOperacionalServico ocorrenciasServico(OcorrenciaOperacionalRepositorio repositorio, Eventos eventos, OficinaRepositorio oficinas) { return new OcorrenciaOperacionalServico(repositorio, eventos, oficinas); }
    @Bean public SugestaoOficinaServico sugestoesServico(SugestaoOficinaRepositorio repositorio, Eventos eventos) { return new SugestaoOficinaServico(repositorio, eventos); }
    @Bean public PerguntaFrequenteServico faqServico(PerguntaFrequenteRepositorio repositorio, Eventos eventos) { return new PerguntaFrequenteServico(repositorio, eventos); }
}
