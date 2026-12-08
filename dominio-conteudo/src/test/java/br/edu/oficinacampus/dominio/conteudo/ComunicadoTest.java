package br.edu.oficinacampus.dominio.conteudo;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Agregado Comunicado")
class ComunicadoTest {
    @Test @DisplayName("aceita um comunicado sem etiqueta")
    void valido() { assertDoesNotThrow(() -> new Comunicado(Controle.novo(Estado.ATIVO), "Mudança de sala", "A oficina de sábado será no Bloco B.", null)); }
    @Test @DisplayName("a mensagem tem pelo menos 10 caracteres e a etiqueta até 40")
    void limites() {
        assertThrows(ErroDominio.class, () -> new Comunicado(Controle.novo(Estado.ATIVO), "Mudança de sala", "Bloco B.", null));
        assertThrows(ErroDominio.class, () -> new Comunicado(Controle.novo(Estado.ATIVO), "Mudança de sala", "A oficina de sábado será no Bloco B.", "x".repeat(41)));
    }
}
