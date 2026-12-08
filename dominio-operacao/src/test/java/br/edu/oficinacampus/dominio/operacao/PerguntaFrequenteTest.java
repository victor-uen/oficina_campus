package br.edu.oficinacampus.dominio.operacao;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Agregado Pergunta frequente")
class PerguntaFrequenteTest {
    @Test @DisplayName("aceita pergunta e resposta; o assunto é opcional")
    void valida() { assertDoesNotThrow(() -> new PerguntaFrequente(Controle.novo(Estado.ATIVO), "Como me inscrevo?", "Entre com a sua conta e clique em Participar.", null)); }
    @Test @DisplayName("pergunta e resposta têm pelo menos 5 caracteres; o assunto até 50")
    void limites() {
        assertThrows(ErroDominio.class, () -> new PerguntaFrequente(Controle.novo(Estado.ATIVO), "Oi?", "Entre com a sua conta.", null));
        assertThrows(ErroDominio.class, () -> new PerguntaFrequente(Controle.novo(Estado.ATIVO), "Como me inscrevo?", "Sim", null));
        assertThrows(ErroDominio.class, () -> new PerguntaFrequente(Controle.novo(Estado.ATIVO), "Como me inscrevo?", "Entre com a sua conta.", "x".repeat(51)));
    }
}
