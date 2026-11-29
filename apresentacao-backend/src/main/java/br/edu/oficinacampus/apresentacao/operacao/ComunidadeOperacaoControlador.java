package br.edu.oficinacampus.apresentacao.operacao;

import br.edu.oficinacampus.apresentacao.compartilhada.ControladorCadastro.Entrada;
import br.edu.oficinacampus.apresentacao.compartilhada.ControladorCadastro.Saida;
import br.edu.oficinacampus.apresentacao.acesso.ContaAtual;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** Portal da comunidade: perguntas frequentes publicadas (consulta aberta) e sugestões de novas oficinas, enviadas com a conta de Lucas. */
@RestController
@RequestMapping("/api/public")
public class ComunidadeOperacaoControlador {
    private final SugestaoOficinaControlador sugestoes;
    private final PerguntaFrequenteControlador faq;
    private final ContaAtual conta;
    public ComunidadeOperacaoControlador(SugestaoOficinaControlador sugestoes, PerguntaFrequenteControlador faq, ContaAtual conta) { this.sugestoes = sugestoes; this.faq = faq; this.conta = conta; }
    @GetMapping("/faq")
    public List<Saida<PerguntaFrequenteFormulario>> perguntasPublicadas() { return faq.listar("", "VISIVEL", "", 0, 100).items(); }
    @PostMapping("/sugestoes")
    public ResponseEntity<Saida<SugestaoOficinaFormulario>> sugerir(@RequestBody Entrada<SugestaoOficinaFormulario> entrada) { return sugestoes.enviar(entrada, conta.portal()); }
}
