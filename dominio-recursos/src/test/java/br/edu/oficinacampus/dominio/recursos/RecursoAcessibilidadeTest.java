package br.edu.oficinacampus.dominio.recursos;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Agregado Recurso de acessibilidade")
class RecursoAcessibilidadeTest {
    static RecursoAcessibilidade recurso(String categoria, String orientacao) { return new RecursoAcessibilidade(Controle.novo(Estado.ATIVO), "Intérprete de Libras", categoria, orientacao, "oficina-1"); }
    @Test @DisplayName("a categoria é Visual, Auditiva, Mobilidade, Comunicação ou Outra")
    void categoria() {
        assertDoesNotThrow(() -> recurso("Auditiva", "Solicite com 48 horas de antecedência."));
        assertThrows(ErroDominio.class, () -> recurso("Cognitiva", "Orientação."));
    }
    @Test @DisplayName("exige a orientação de utilização")
    void orientacao() { assertThrows(ErroDominio.class, () -> recurso("Auditiva", null)); }
}
