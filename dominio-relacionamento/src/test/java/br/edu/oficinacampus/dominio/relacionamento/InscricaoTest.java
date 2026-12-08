package br.edu.oficinacampus.dominio.relacionamento;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** A inscrição só guarda os próprios dados. Vagas, inscrição repetida e cancelamento ficam em InscricaoServico. */
@DisplayName("Agregado Inscrição")
class InscricaoTest {
    static Inscricao inscricao(String situacao) {
        return new Inscricao(Controle.novo(Estado.ATIVO), "Ana Lima", "ana.lima@example.com", "(81) 98888-0002", "Estudante", "oficina-1", situacao);
    }
    @Test @DisplayName("começa confirmada")
    void comecaConfirmada() {
        assertEquals(Inscricao.CONFIRMADA, inscricao(null).situacao());
        assertTrue(inscricao(null).confirmada());
    }
    @Test @DisplayName("a situação é Confirmada ou Cancelada")
    void situacoes() { assertThrows(ErroDominio.class, () -> inscricao("Pendente")); }
    @Test @DisplayName("cancelar muda a situação e mantém a conta e o participante")
    void cancelar() {
        var cancelada = inscricao(null).comVinculos("conta-1", "participante-1").cancelada();
        assertFalse(cancelada.confirmada());
        assertEquals(Inscricao.CANCELADA, cancelada.situacao());
        assertEquals(List.of("conta-1", "participante-1"), List.of(cancelada.usuario(), cancelada.participante()));
    }
    @Test @DisplayName("os contatos seguem as mesmas regras do participante")
    void contatos() {
        assertThrows(ErroDominio.class, () -> new Inscricao(Controle.novo(Estado.ATIVO), "Ana Lima", "ana.example.com", "(81) 98888-0002", "Estudante", "oficina-1", null));
        assertThrows(ErroDominio.class, () -> new Inscricao(Controle.novo(Estado.ATIVO), "Ana Lima", "ana@example.com", "telefone", "Estudante", "oficina-1", null));
    }
    @Test @DisplayName("a conta e o participante guardam só identidades válidas")
    void vinculos() { assertThrows(ErroDominio.class, () -> inscricao(null).comVinculos("duas palavras", "")); }
}
