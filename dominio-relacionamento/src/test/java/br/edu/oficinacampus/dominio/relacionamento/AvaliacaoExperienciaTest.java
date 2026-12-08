package br.edu.oficinacampus.dominio.relacionamento;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Só quem participou avalia, depois da oficina e uma vez: regras conferidas em AvaliacaoExperienciaServico. */
@DisplayName("Agregado Avaliação")
class AvaliacaoExperienciaTest {
    static AvaliacaoExperiencia avaliacao(Integer nota, String aspecto) {
        return new AvaliacaoExperiencia(Controle.novo(Estado.ATIVO), nota, aspecto, "Gostei muito da prática.", null, "oficina-1");
    }
    @Test @DisplayName("a nota vai de 1 a 5")
    void nota() {
        assertDoesNotThrow(() -> avaliacao(5, "Conteúdo da oficina"));
        assertThrows(ErroDominio.class, () -> avaliacao(0, "Conteúdo da oficina"));
        assertThrows(ErroDominio.class, () -> avaliacao(6, "Conteúdo da oficina"));
    }
    @Test @DisplayName("avalia um dos três aspectos")
    void aspecto() { assertThrows(ErroDominio.class, () -> avaliacao(4, "Preço")); }
    @Test @DisplayName("guarda a conta de quem avaliou")
    void conta() { assertEquals("conta-1", avaliacao(4, "Organização e espaço").comUsuario("conta-1").usuario()); }
}
