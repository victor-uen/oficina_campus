package br.edu.oficinacampus.dominio.operacao;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Agregado Ocorrência operacional")
class OcorrenciaOperacionalTest {
    static OcorrenciaOperacional ocorrencia(String descricao, String situacao) {
        return new OcorrenciaOperacional(Controle.novo(Estado.ATIVO), "Projetor sem imagem", descricao, "Sala 204", situacao, "oficina-1");
    }
    @Test @DisplayName("a situação é Aberta, Em atendimento ou Resolvida")
    void situacao() {
        assertDoesNotThrow(() -> ocorrencia("O cabo HDMI não funciona.", "Aberta"));
        assertThrows(ErroDominio.class, () -> ocorrencia("O cabo HDMI não funciona.", "Fechada"));
    }
    @Test @DisplayName("exige uma descrição do que aconteceu")
    void descricao() { assertThrows(ErroDominio.class, () -> ocorrencia(null, "Aberta")); }
}
