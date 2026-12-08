package br.edu.oficinacampus.dominio.recursos;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Agregado Equipamento")
class FichaEquipamentoTest {
    static FichaEquipamento equipamento(String tipo, List<String> oficinas) { return new FichaEquipamento(Controle.novo(Estado.ATIVO), "Projetor", tipo, null, oficinas); }
    @Test @DisplayName("pode existir sem reserva e ser reservado para várias oficinas")
    void reservas() {
        assertEquals(List.of(), equipamento("Audiovisual", null).oficinas());
        assertEquals(List.of("oficina-1", "oficina-2"), equipamento("Audiovisual", List.of("oficina-1", "oficina-2")).oficinas());
    }
    @Test @DisplayName("não repete a mesma oficina na reserva")
    void semRepeticao() { assertThrows(ErroDominio.class, () -> equipamento("Audiovisual", List.of("oficina-1", "oficina-1"))); }
    @Test @DisplayName("o tipo é Audiovisual, Informática, Ferramenta ou Outro")
    void tipo() { assertThrows(ErroDominio.class, () -> equipamento("Mobiliário", null)); }
}
