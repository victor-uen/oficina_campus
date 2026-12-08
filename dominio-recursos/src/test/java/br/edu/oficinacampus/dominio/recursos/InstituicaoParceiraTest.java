package br.edu.oficinacampus.dominio.recursos;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Agregado Instituição parceira")
class InstituicaoParceiraTest {
    static InstituicaoParceira parceira(String modalidade, List<String> oficinas) { return new InstituicaoParceira(Controle.novo(Estado.ATIVO), "Biblioteca Municipal", modalidade, null, oficinas); }
    @Test @DisplayName("apoia várias oficinas, sem repetir")
    void oficinas() {
        assertEquals(2, parceira("Cultural", List.of("oficina-1", "oficina-2")).oficinas().size());
        assertThrows(ErroDominio.class, () -> parceira("Cultural", List.of("oficina-1", "oficina-1")));
    }
    @Test @DisplayName("a modalidade de apoio é Divulgação, Cultural ou Institucional")
    void modalidade() { assertThrows(ErroDominio.class, () -> parceira("Financeira", null)); }
}
