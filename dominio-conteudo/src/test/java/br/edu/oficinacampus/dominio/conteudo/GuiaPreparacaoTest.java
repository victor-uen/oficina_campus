package br.edu.oficinacampus.dominio.conteudo;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Agregado Guia de preparação")
class GuiaPreparacaoTest {
    static GuiaPreparacao guia(String titulo, String instrucoes, String oficina) { return new GuiaPreparacao(Controle.novo(Estado.ATIVO), titulo, null, instrucoes, oficina); }
    @Test @DisplayName("aceita um guia com instruções; o resumo é opcional")
    void valido() { assertDoesNotThrow(() -> guia("Antes da oficina", "Instale o editor e traga o notebook carregado.", "oficina-1")); }
    @Test @DisplayName("as instruções têm pelo menos 10 caracteres")
    void instrucoes() { assertThrows(ErroDominio.class, () -> guia("Antes da oficina", "Instale.", "oficina-1")); }
    @Test @DisplayName("pertence a uma oficina")
    void oficina() { assertThrows(ErroDominio.class, () -> guia("Antes da oficina", "Instale o editor de código.", null)); }
}
