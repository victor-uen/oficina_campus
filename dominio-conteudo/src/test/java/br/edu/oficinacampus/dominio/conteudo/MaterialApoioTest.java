package br.edu.oficinacampus.dominio.conteudo;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Agregado Material de apoio")
class MaterialApoioTest {
    static MaterialApoio material(String titulo, String endereco) { return new MaterialApoio(Controle.novo(Estado.ATIVO), titulo, endereco, null, "oficina-1"); }
    @Test @DisplayName("aceita um material com título, endereço e oficina")
    void valido() { assertDoesNotThrow(() -> material("Slides da aula", "https://exemplo.org/slides")); }
    @Test @DisplayName("o endereço é uma URL http ou https")
    void endereco() {
        assertThrows(ErroDominio.class, () -> material("Slides da aula", "exemplo.org/slides"));
        assertThrows(ErroDominio.class, () -> material("Slides da aula", null));
    }
    @Test @DisplayName("pertence a uma oficina e o título tem de 3 a 100 caracteres")
    void oficinaETitulo() {
        assertThrows(ErroDominio.class, () -> new MaterialApoio(Controle.novo(Estado.ATIVO), "Slides", "https://exemplo.org", null, null));
        assertThrows(ErroDominio.class, () -> material("ab", "https://exemplo.org"));
    }
}
