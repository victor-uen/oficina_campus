package br.edu.oficinacampus.apresentacao.operacao;

import br.edu.oficinacampus.dominio.operacao.OcorrenciaOperacional;
import br.edu.oficinacampus.aplicacao.operacao.OcorrenciaOperacionalServico;
import br.edu.oficinacampus.dominio.compartilhado.Controle;
import br.edu.oficinacampus.apresentacao.compartilhada.ControladorCadastro;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/registros/ocorrencias")
public class OcorrenciaOperacionalControlador extends ControladorCadastro<OcorrenciaOperacional, OcorrenciaOperacionalFormulario> {
    public OcorrenciaOperacionalControlador(OcorrenciaOperacionalServico servico) { super("ocorrencias", servico); }
    protected OcorrenciaOperacional agregado(OcorrenciaOperacionalFormulario dados, Controle controle) {
        return new OcorrenciaOperacional(controle, dados.titulo(), dados.descricao(), dados.local(), dados.situacao(), dados.oficina());
    }
    protected OcorrenciaOperacionalFormulario formulario(OcorrenciaOperacional agregado) { return new OcorrenciaOperacionalFormulario(agregado.titulo(), agregado.descricao(), agregado.local(), agregado.situacao(), agregado.oficina()); }
}
