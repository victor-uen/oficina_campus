package br.edu.oficinacampus.dominio.relacionamento;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** As vagas (participantes ativos por oficina) são conferidas em FichaParticipanteServico. */
@DisplayName("Agregado Participante")
class FichaParticipanteTest {
    static FichaParticipante participante(String email, String telefone, String oficina) {
        return new FichaParticipante(Controle.novo(Estado.ATIVO), "Lucas Costa", email, telefone, "Estudante", null, oficina);
    }
    @Test @DisplayName("aceita um participante com contatos válidos; observações são opcionais")
    void valido() { assertDoesNotThrow(() -> participante("lucas@example.com", "(81) 98888-0001", "oficina-1")); }
    @Test @DisplayName("exige e-mail e telefone válidos")
    void contatos() {
        assertThrows(ErroDominio.class, () -> participante("lucas.example.com", "(81) 98888-0001", "oficina-1"));
        assertThrows(ErroDominio.class, () -> participante("lucas@example.com", "9999-000", "oficina-1"));
    }
    @Test @DisplayName("pertence a uma oficina")
    void oficina() { assertThrows(ErroDominio.class, () -> participante("lucas@example.com", "(81) 98888-0001", null)); }
}
