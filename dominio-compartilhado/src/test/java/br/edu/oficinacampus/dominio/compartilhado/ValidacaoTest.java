package br.edu.oficinacampus.dominio.compartilhado;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** Regras de valor usadas por todos os agregados. Cada agregado só escolhe os limites de cada campo. */
@DisplayName("Validação de valores (regras comuns dos agregados)")
class ValidacaoTest {
    @Test @DisplayName("texto obrigatório não aceita vazio; opcional vira texto vazio")
    void obrigatorioEOpcional() {
        var erro = assertThrows(ErroDominio.class, () -> Validacao.texto("Título", "  ", 1, 100, true));
        assertEquals("Título é obrigatório.", erro.getMessage());
        assertEquals("", Validacao.texto("Descrição", null, 0, 300, false));
    }
    @Test @DisplayName("texto é aparado e respeita o mínimo e o máximo")
    void limitesDeTexto() {
        assertEquals("Oficina", Validacao.texto("Título", "  Oficina  ", 3, 100, true));
        assertThrows(ErroDominio.class, () -> Validacao.texto("Título", "ab", 3, 100, true));
        assertThrows(ErroDominio.class, () -> Validacao.texto("Título", "x".repeat(101), 3, 100, true));
    }
    @Test @DisplayName("linha única recusa quebra de linha")
    void linhaUnica() {
        assertThrows(ErroDominio.class, () -> Validacao.linha("Título", "Primeira\nSegunda", 5, 100, true));
    }
    @Test @DisplayName("opção precisa ser uma das opções da lista")
    void opcoes() {
        assertEquals("Online", Validacao.opcao("Modalidade", "Online", "Presencial", "Online"));
        assertThrows(ErroDominio.class, () -> Validacao.opcao("Modalidade", "Remota", "Presencial", "Online"));
    }
    @Test @DisplayName("número inteiro fica entre o mínimo e o máximo")
    void inteiros() {
        assertEquals(5, Validacao.inteiro("Nota", 5, 1, 5, true));
        assertThrows(ErroDominio.class, () -> Validacao.inteiro("Nota", 0, 1, 5, true));
        assertThrows(ErroDominio.class, () -> Validacao.inteiro("Nota", 6, 1, 5, true));
        assertThrows(ErroDominio.class, () -> Validacao.inteiro("Nota", null, 1, 5, true));
    }
    @Test @DisplayName("e-mail precisa de usuário, arroba e domínio")
    void email() {
        assertEquals("ana@example.com", Validacao.email("E-mail", "ana@example.com"));
        assertThrows(ErroDominio.class, () -> Validacao.email("E-mail", "ana.example.com"));
        assertThrows(ErroDominio.class, () -> Validacao.email("E-mail", "ana@exemplo"));
    }
    @Test @DisplayName("telefone tem de 8 a 15 dígitos e só aceita números, espaço, parênteses, hífen e +")
    void telefone() {
        assertEquals("(81) 99999-0000", Validacao.telefone("Telefone", "(81) 99999-0000", true));
        assertEquals("+55 81 99999-0000", Validacao.telefone("Telefone", "+55 81 99999-0000", true));
        assertThrows(ErroDominio.class, () -> Validacao.telefone("Telefone", "telefone", true));
        assertThrows(ErroDominio.class, () -> Validacao.telefone("Telefone", "9999-000", true));
    }
    @Test @DisplayName("data e horário existem e seguem AAAA-MM-DDTHH:MM")
    void dataHora() {
        assertEquals("2026-11-05T14:00", Validacao.dataHora("Data", "2026-11-05T14:00"));
        assertThrows(ErroDominio.class, () -> Validacao.dataHora("Data", "2026-02-31T10:00"));
        assertThrows(ErroDominio.class, () -> Validacao.dataHora("Data", "05/11/2026 14:00"));
    }
    @Test @DisplayName("endereço de material aceita http ou https com host")
    void endereco() {
        assertEquals("http://exemplo.org/a", Validacao.endereco("Endereço", "http://exemplo.org/a"));
        assertThrows(ErroDominio.class, () -> Validacao.endereco("Endereço", "exemplo.org"));
        assertThrows(ErroDominio.class, () -> Validacao.endereco("Endereço", "ftp://exemplo.org"));
    }
    @Test @DisplayName("link de reunião, quando informado, precisa de https://")
    void enderecoSeguro() {
        assertEquals("", Validacao.enderecoSeguro("Link", ""));
        assertEquals("https://meet.google.com/abc", Validacao.enderecoSeguro("Link", "https://meet.google.com/abc"));
        assertThrows(ErroDominio.class, () -> Validacao.enderecoSeguro("Link", "http://meet.google.com/abc"));
        assertThrows(ErroDominio.class, () -> Validacao.enderecoSeguro("Link", "reunião amanhã"));
    }
    @Test @DisplayName("referência a outro agregado guarda só a identidade")
    void referencia() {
        assertEquals("a1b2-c3", Validacao.referencia("Oficina", " a1b2-c3 ", true));
        assertEquals("", Validacao.referencia("Oficina", null, false));
        assertThrows(ErroDominio.class, () -> Validacao.referencia("Oficina", null, true));
        assertThrows(ErroDominio.class, () -> Validacao.referencia("Oficina", "duas palavras", true));
        assertThrows(ErroDominio.class, () -> Validacao.referencia("Oficina", "x".repeat(65), true));
    }
    @Test @DisplayName("lista de referências respeita o mínimo e não repete")
    void referencias() {
        assertEquals(List.of(), Validacao.referencias("Oficinas", null, 0));
        assertThrows(ErroDominio.class, () -> Validacao.referencias("Instrutores", List.of(), 1));
        assertThrows(ErroDominio.class, () -> Validacao.referencias("Instrutores", List.of("a", "a"), 1));
    }
    @Test @DisplayName("componentes: pelo menos um, sem vazios, com cópia protegida")
    void componentes() {
        var entrada = new ArrayList<>(List.of(" Papel ", "Caneta"));
        var saida = Validacao.componentes(entrada);
        entrada.clear();
        assertEquals(List.of("Papel", "Caneta"), saida);
        assertThrows(UnsupportedOperationException.class, () -> saida.add("Borracha"));
        assertThrows(ErroDominio.class, () -> Validacao.componentes(List.of()));
        assertThrows(ErroDominio.class, () -> Validacao.componentes(List.of("Papel", " ")));
    }
}
