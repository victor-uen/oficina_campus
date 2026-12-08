package br.edu.oficinacampus.dominio.relacionamento;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Agregado Atendimento")
class SolicitacaoAtendimentoTest {
    static SolicitacaoAtendimento atendimento() {
        return new SolicitacaoAtendimento(Controle.novo(Estado.ATIVO), "Como enviar uma sugestão?", "Gostaria de sugerir um tema.", "Dúvida");
    }
    @Test @DisplayName("começa Aberto, sem resposta")
    void comecaAberto() {
        assertEquals(SolicitacaoAtendimento.ABERTO, atendimento().situacao());
        assertEquals("", atendimento().resposta());
    }
    @Test @DisplayName("a organização responde com Respondido ou Encerrado e um texto")
    void responder() {
        var r = atendimento().responder("Respondido", "  Use o botão Sugerir uma oficina.  ");
        assertEquals("Respondido", r.situacao());
        assertEquals("Use o botão Sugerir uma oficina.", r.resposta());
        assertThrows(ErroDominio.class, () -> atendimento().responder("Aberto", "Resposta válida."));
        assertThrows(ErroDominio.class, () -> atendimento().responder("Encerrado", ""));
    }
    @Test @DisplayName("a categoria é Dúvida, Problema no portal ou Outro")
    void categoria() { assertThrows(ErroDominio.class, () -> new SolicitacaoAtendimento(Controle.novo(Estado.ATIVO), "Assunto válido", "Descrição válida.", "Elogio")); }
}
