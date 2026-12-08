package br.edu.oficinacampus.dominio.operacao;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Agregado Tarefa de organização")
class TarefaOrganizacaoTest {
    static TarefaOrganizacao tarefa(String situacao) { return new TarefaOrganizacao(Controle.novo(Estado.ATIVO), "Reservar projetor", null, "Beatriz", situacao, "oficina-1"); }
    @Test @DisplayName("a situação é Pendente, Em andamento ou Concluída")
    void situacao() {
        assertDoesNotThrow(() -> tarefa("Concluída"));
        assertThrows(ErroDominio.class, () -> tarefa("Cancelada"));
    }
    @Test @DisplayName("pertence a uma oficina")
    void oficina() { assertThrows(ErroDominio.class, () -> new TarefaOrganizacao(Controle.novo(Estado.ATIVO), "Reservar projetor", null, null, "Pendente", null)); }
}
