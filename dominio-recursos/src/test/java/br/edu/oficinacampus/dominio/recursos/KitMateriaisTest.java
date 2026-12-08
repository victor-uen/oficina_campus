package br.edu.oficinacampus.dominio.recursos;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Agregado Kit de materiais")
class KitMateriaisTest {
    static KitMateriais kit(List<String> componentes) { return new KitMateriais(Controle.novo(Estado.ATIVO), "Kit de eletrônica", null, componentes, "oficina-1"); }
    @Test @DisplayName("tem pelo menos um componente, sem componentes vazios")
    void componentes() {
        assertEquals(List.of("Protoboard", "LEDs"), kit(List.of(" Protoboard ", "LEDs")).componentes());
        assertThrows(ErroDominio.class, () -> kit(List.of()));
        assertThrows(ErroDominio.class, () -> kit(List.of("Protoboard", "")));
    }
    @Test @DisplayName("pertence a uma oficina")
    void oficina() { assertThrows(ErroDominio.class, () -> new KitMateriais(Controle.novo(Estado.ATIVO), "Kit", null, List.of("LEDs"), null)); }
}
