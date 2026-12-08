package br.edu.oficinacampus.dominio.acesso;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Política de senha")
class PoliticaSenhaTest {
    @Test @DisplayName("aceita de 8 a 72 caracteres com letras e números")
    void valida() { assertEquals("campus2026", PoliticaSenha.exigir("campus2026", "lucas@example.com")); }
    @Test @DisplayName("recusa senha curta, só de letras ou só de números")
    void fraca() {
        assertThrows(ErroDominio.class, () -> PoliticaSenha.exigir("curta1", "lucas@example.com"));
        assertThrows(ErroDominio.class, () -> PoliticaSenha.exigir("somenteletras", "lucas@example.com"));
        assertThrows(ErroDominio.class, () -> PoliticaSenha.exigir("12345678", "lucas@example.com"));
    }
    @Test @DisplayName("recusa espaço nas pontas, senha vazia e senha igual ao e-mail")
    void outras() {
        assertThrows(ErroDominio.class, () -> PoliticaSenha.exigir(" campus2026", "lucas@example.com"));
        assertThrows(ErroDominio.class, () -> PoliticaSenha.exigir(null, "lucas@example.com"));
        assertThrows(ErroDominio.class, () -> PoliticaSenha.exigir("lucas1@example.com", "lucas1@example.com"));
    }
}
