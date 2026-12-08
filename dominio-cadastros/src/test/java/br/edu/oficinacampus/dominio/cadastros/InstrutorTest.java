package br.edu.oficinacampus.dominio.cadastros;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Agregado Instrutor")
class InstrutorTest {
    static Instrutor instrutor(String nome, String apresentacao, String especialidade, String contato) {
        return new Instrutor(Controle.novo(Estado.ATIVO), nome, apresentacao, especialidade, contato);
    }
    @Test @DisplayName("aceita um instrutor sem contato profissional")
    void valido() { assertDoesNotThrow(() -> instrutor("Ana Ribeiro", "Educadora em tecnologia.", "Programação criativa", null)); }
    @Test @DisplayName("exige nome, apresentação e especialidade")
    void obrigatorios() {
        assertThrows(ErroDominio.class, () -> instrutor(null, "Texto", "Área", null));
        assertThrows(ErroDominio.class, () -> instrutor("Ana", null, "Área", null));
        assertThrows(ErroDominio.class, () -> instrutor("Ana", "Texto", null, null));
    }
    @Test @DisplayName("limita o tamanho do nome (100) e do contato (254)")
    void limites() {
        assertThrows(ErroDominio.class, () -> instrutor("x".repeat(101), "Texto", "Área", null));
        assertThrows(ErroDominio.class, () -> instrutor("Ana", "Texto", "Área", "x".repeat(255)));
    }
}
