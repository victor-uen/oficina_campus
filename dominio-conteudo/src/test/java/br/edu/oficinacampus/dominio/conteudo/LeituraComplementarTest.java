package br.edu.oficinacampus.dominio.conteudo;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Agregado Leitura complementar")
class LeituraComplementarTest {
    static LeituraComplementar leitura(String tipo, String obrigatoriedade, Integer ordem) {
        return new LeituraComplementar(Controle.novo(Estado.ATIVO), "Pensamento computacional", "Jeannette Wing", tipo, null, obrigatoriedade, ordem, "oficina-1");
    }
    @Test @DisplayName("aceita uma leitura com tipo, obrigatoriedade e ordem")
    void valida() { assertDoesNotThrow(() -> leitura("Artigo", "Opcional", 1)); }
    @Test @DisplayName("o tipo é Livro, Capítulo, Artigo ou Outro; a obrigatoriedade é Obrigatória ou Opcional")
    void opcoes() {
        assertThrows(ErroDominio.class, () -> leitura("Vídeo", "Opcional", 1));
        assertThrows(ErroDominio.class, () -> leitura("Artigo", "Talvez", 1));
    }
    @Test @DisplayName("a ordem sugerida vai de 1 a 50")
    void ordem() {
        assertThrows(ErroDominio.class, () -> leitura("Artigo", "Opcional", 0));
        assertThrows(ErroDominio.class, () -> leitura("Artigo", "Opcional", 51));
    }
}
