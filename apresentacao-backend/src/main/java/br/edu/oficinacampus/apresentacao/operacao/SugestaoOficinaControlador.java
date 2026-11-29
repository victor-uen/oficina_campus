package br.edu.oficinacampus.apresentacao.operacao;

import br.edu.oficinacampus.dominio.operacao.SugestaoOficina;
import br.edu.oficinacampus.aplicacao.operacao.SugestaoOficinaServico;
import br.edu.oficinacampus.apresentacao.acesso.ContaPortal;
import br.edu.oficinacampus.dominio.compartilhado.*;
import br.edu.oficinacampus.apresentacao.compartilhada.ControladorCadastro;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Sugestões: chegam pelo portal da comunidade. A organização consulta, responde (situação e resposta),
 * arquiva e restaura; não cadastra nem edita o que Lucas escreveu.
 */
@RestController
@RequestMapping("/api/registros/sugestoes")
public class SugestaoOficinaControlador extends ControladorCadastro<SugestaoOficina, SugestaoOficinaFormulario> {
    private static final String ENVIADA_PELO_PORTAL = "Sugestões são enviadas pelo portal da comunidade; a organização responde.";
    private final SugestaoOficinaServico servico;
    public SugestaoOficinaControlador(SugestaoOficinaServico servico) { super("sugestoes", servico); this.servico = servico; }
    protected SugestaoOficina agregado(SugestaoOficinaFormulario dados, Controle controle) {
        return new SugestaoOficina(controle, dados.titulo(), dados.descricao(), dados.justificativa(), dados.publico(), dados.situacao(), dados.resposta(), "");
    }
    protected SugestaoOficinaFormulario formulario(SugestaoOficina s) {
        return new SugestaoOficinaFormulario(s.titulo(), s.descricao(), s.justificativa(), s.publico(), s.situacao(), s.resposta());
    }
    @Override public ResponseEntity<Saida<SugestaoOficinaFormulario>> criar(@RequestBody Entrada<SugestaoOficinaFormulario> entrada) { throw ErroDominio.conflito(ENVIADA_PELO_PORTAL); }
    @Override public Saida<SugestaoOficinaFormulario> editar(@PathVariable String id, @RequestBody Entrada<SugestaoOficinaFormulario> entrada) { throw ErroDominio.conflito(ENVIADA_PELO_PORTAL); }
    /** Resposta da organização: informe a situação (Em análise, Aprovada ou Não aprovada) e a resposta. */
    @PostMapping("/{id}/responder")
    public Saida<SugestaoOficinaFormulario> responder(@PathVariable String id, @RequestBody Entrada<SugestaoOficinaFormulario> entrada) {
        exigirDados(entrada);
        return saida(servico.responder(id, entrada.versao(), entrada.dados().situacao(), entrada.dados().resposta()));
    }
    /** Envio pelo portal, com a conta de Lucas. */
    public ResponseEntity<Saida<SugestaoOficinaFormulario>> enviar(Entrada<SugestaoOficinaFormulario> entrada, ContaPortal conta) {
        exigirDados(entrada);
        return criada(servico.enviar(conta.id(), c -> agregado(entrada.dados(), c)));
    }
}
