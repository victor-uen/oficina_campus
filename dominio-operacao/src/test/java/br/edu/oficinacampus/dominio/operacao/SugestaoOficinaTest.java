package br.edu.oficinacampus.dominio.operacao;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Agregado Sugestão de oficina")
class SugestaoOficinaTest {
    static SugestaoOficina sugestao() {
        return new SugestaoOficina(Controle.novo(Estado.ATIVO), "Introdução ao Arduino", "Montar o primeiro circuito.", "Aproximar a comunidade da eletrônica.", "Iniciantes");
    }
    @Test @DisplayName("começa como Recebida, sem resposta")
    void comecaRecebida() {
        assertEquals(SugestaoOficina.RECEBIDA, sugestao().situacao());
        assertEquals("", sugestao().resposta());
    }
    @Test @DisplayName("a organização responde com Em análise, Aprovada ou Não aprovada e um texto")
    void responder() {
        var s = sugestao();
        assertEquals("Aprovada", s.responder("Aprovada", "Vamos incluir no próximo semestre.").situacao());
        assertEquals("Em análise", s.responder("Em análise", "Estamos procurando um instrutor.").situacao());
        assertThrows(ErroDominio.class, () -> s.responder("Recebida", "Resposta válida."), "não volta a Recebida");
        assertThrows(ErroDominio.class, () -> s.responder("Não aprovada", null), "a resposta é obrigatória");
    }
    @Test @DisplayName("o título ocupa uma única linha")
    void titulo() {
        assertThrows(ErroDominio.class, () -> new SugestaoOficina(Controle.novo(Estado.ATIVO), "Introdução\nao Arduino", "Montar o primeiro circuito.", "Aproximar a comunidade.", "Iniciantes"));
    }
    @Test @DisplayName("guarda a conta de quem enviou")
    void conta() { assertEquals("conta-1", sugestao().comUsuario("conta-1").usuario()); }
}
