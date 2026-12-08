package br.edu.oficinacampus.dominio.cadastros;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** Agregado raiz do contexto Cadastros. As regras que olham outras fichas (agenda, capacidade) ficam em OficinaServico. */
@DisplayName("Agregado Oficina")
class OficinaTest {
    static Oficina presencial(String data, int duracao) {
        return new Oficina(Controle.novo(Estado.ATIVO), "Programação criativa", "Lógica e criatividade.", "Presencial", duracao, 20, data, "espaco-1", List.of("instrutor-1"));
    }
    static Oficina online(String link) {
        return new Oficina(Controle.novo(Estado.ATIVO), "Dados que contam histórias", "Visualizações.", "Online", 90, 50, "2026-11-12T19:00", "", List.of("instrutor-1"), link);
    }
    static Oficina com(String modalidade, Integer duracao, Integer limite, String data, String espaco, List<String> instrutores) {
        return new Oficina(Controle.novo(Estado.ATIVO), "Título", "Apresentação.", modalidade, duracao, limite, data, espaco, instrutores);
    }

    @Nested @DisplayName("ao ser criada")
    class Criacao {
        @Test @DisplayName("aceita uma oficina presencial completa")
        void valida() { assertDoesNotThrow(() -> presencial("2026-11-05T14:00", 120)); }
        @Test @DisplayName("exige título, apresentação, duração, limite e data")
        void camposObrigatorios() {
            assertThrows(ErroDominio.class, () -> new Oficina(Controle.novo(Estado.ATIVO), null, "Texto", "Presencial", 60, 20, "2026-11-05T14:00", "e", List.of("i")));
            assertThrows(ErroDominio.class, () -> new Oficina(Controle.novo(Estado.ATIVO), "Título", null, "Presencial", 60, 20, "2026-11-05T14:00", "e", List.of("i")));
            assertThrows(ErroDominio.class, () -> com("Presencial", null, 20, "2026-11-05T14:00", "e", List.of("i")));
            assertThrows(ErroDominio.class, () -> com("Presencial", 60, null, "2026-11-05T14:00", "e", List.of("i")));
            assertThrows(ErroDominio.class, () -> com("Presencial", 60, 20, null, "e", List.of("i")));
        }
        @Test @DisplayName("dura de 1 a 480 minutos e recebe de 1 a 1000 participantes")
        void limitesNumericos() {
            assertThrows(ErroDominio.class, () -> com("Presencial", 0, 20, "2026-11-05T14:00", "e", List.of("i")));
            assertThrows(ErroDominio.class, () -> com("Presencial", 481, 20, "2026-11-05T14:00", "e", List.of("i")));
            assertThrows(ErroDominio.class, () -> com("Presencial", 60, 0, "2026-11-05T14:00", "e", List.of("i")));
            assertThrows(ErroDominio.class, () -> com("Presencial", 60, 1001, "2026-11-05T14:00", "e", List.of("i")));
        }
        @Test @DisplayName("só aceita as modalidades Presencial, Online e Híbrida")
        void modalidades() { assertThrows(ErroDominio.class, () -> com("Remota", 60, 20, "2026-11-05T14:00", "e", List.of("i"))); }
        @Test @DisplayName("tem pelo menos um instrutor, sem repetir")
        void instrutores() {
            assertThrows(ErroDominio.class, () -> com("Presencial", 60, 20, "2026-11-05T14:00", "e", List.of()));
            assertThrows(ErroDominio.class, () -> com("Presencial", 60, 20, "2026-11-05T14:00", "e", List.of("i", "i")));
        }
        @Test @DisplayName("recusa data inexistente ou fora do formato AAAA-MM-DDTHH:MM")
        void data() {
            assertThrows(ErroDominio.class, () -> com("Presencial", 60, 20, "2026-02-31T10:00", "e", List.of("i")));
            assertThrows(ErroDominio.class, () -> com("Presencial", 60, 20, "05/11/2026 14:00", "e", List.of("i")));
        }
    }

    @Nested @DisplayName("espaço e link da reunião")
    class EspacoELink {
        @Test @DisplayName("presencial e híbrida precisam de espaço; online dispensa")
        void espaco() {
            var erro = assertThrows(ErroDominio.class, () -> com("Híbrida", 60, 20, "2026-11-05T14:00", "", List.of("i")));
            assertEquals("Espaço é obrigatório, exceto quando Modalidade for Online.", erro.getMessage());
            assertFalse(online("https://meet.google.com/a").usaEspaco());
            assertTrue(presencial("2026-11-05T14:00", 60).usaEspaco());
        }
        @Test @DisplayName("o link, quando informado, começa com https://")
        void formatoDoLink() {
            assertDoesNotThrow(() -> online("https://meet.google.com/abc-defg-hij"));
            assertThrows(ErroDominio.class, () -> online("http://meet.google.com/abc-defg-hij"));
            assertThrows(ErroDominio.class, () -> online("reunião amanhã"));
        }
        @Test @DisplayName("online e híbrida acontecem em reunião; presencial não")
        void temReuniao() {
            assertTrue(online("https://meet.google.com/a").temReuniao());
            assertFalse(presencial("2026-11-05T14:00", 60).temReuniao());
        }
    }

    @Nested @DisplayName("agenda")
    class Agenda {
        @Test @DisplayName("termina no início mais a duração")
        void fim() { assertEquals(LocalDateTime.parse("2026-11-05T16:00"), presencial("2026-11-05T14:00", 120).fim()); }
        @Test @DisplayName("está realizada a partir do horário de término")
        void realizada() {
            Oficina o = presencial("2026-09-10T14:00", 90);
            assertFalse(o.realizada(LocalDateTime.parse("2026-09-10T15:29")));
            assertTrue(o.realizada(LocalDateTime.parse("2026-09-10T15:30")));
        }
        @Test @DisplayName("se sobrepõe a outra quando uma começa antes de a outra terminar")
        void sobreposicao() {
            Oficina a = presencial("2026-11-05T14:00", 120), b = presencial("2026-11-05T15:30", 60), c = presencial("2026-11-05T16:00", 60);
            assertTrue(a.sobrepoe(b));
            assertTrue(b.sobrepoe(a));
            assertFalse(a.sobrepoe(c), "uma termina às 16h e a outra começa às 16h");
        }
    }
}
