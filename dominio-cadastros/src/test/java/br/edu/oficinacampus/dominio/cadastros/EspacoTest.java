package br.edu.oficinacampus.dominio.cadastros;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Agregado Espaço")
class EspacoTest {
    static Espaco espaco(String nome, String localizacao, String descricao, Integer capacidade) {
        return new Espaco(Controle.novo(Estado.ATIVO), nome, localizacao, descricao, capacidade);
    }
    @Test @DisplayName("aceita um espaço com nome, localização e capacidade; a descrição é opcional")
    void valido() { assertDoesNotThrow(() -> espaco("Laboratório Criativo", "Bloco A · sala 204", null, 30)); }
    @Test @DisplayName("exige nome, localização e capacidade")
    void obrigatorios() {
        assertThrows(ErroDominio.class, () -> espaco(null, "Bloco A", null, 30));
        assertThrows(ErroDominio.class, () -> espaco("Sala", null, null, 30));
        assertThrows(ErroDominio.class, () -> espaco("Sala", "Bloco A", null, null));
    }
    @Test @DisplayName("comporta de 1 a 1000 pessoas")
    void capacidade() {
        assertThrows(ErroDominio.class, () -> espaco("Sala", "Bloco A", null, 0));
        assertThrows(ErroDominio.class, () -> espaco("Sala", "Bloco A", null, 1001));
    }
}
