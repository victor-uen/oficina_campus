package br.edu.oficinacampus.dominio.compartilhado;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Ciclo de vida das fichas (padrão Strategy; ver docs/padroes.md). */
@DisplayName("Ciclo de vida das fichas (PoliticaCiclo)")
class PoliticaCicloTest {
    @Test @DisplayName("fichas comuns ficam ativas ou arquivadas; arquivadas não são editadas, exceto na operação")
    void preservarCiclosIndependentes() {
        var comum = new PoliticaCiclo.Padrao();
        assertEquals(Estado.ATIVO, comum.inicial());
        assertEquals(Estado.ARQUIVADO, comum.transitar(Estado.ATIVO, "arquivar"));
        assertFalse(comum.podeEditar(Estado.ARQUIVADO));
        assertEquals(Estado.ATIVO, comum.transitar(Estado.ARQUIVADO, "restaurar"));
        assertThrows(ErroDominio.class, () -> comum.transitar(Estado.ATIVO, "publicar"));
        assertTrue(new PoliticaCiclo.Operacao().podeEditar(Estado.ARQUIVADO));
    }
    @Test @DisplayName("conteúdo começa oculto, é publicado e, restaurado, volta oculto")
    void restauracaoDeConteudoExigeNovaPublicacao() {
        var conteudo = new PoliticaCiclo.Conteudo();
        assertEquals(Estado.OCULTO, conteudo.inicial());
        assertEquals(Estado.VISIVEL, conteudo.transitar(Estado.OCULTO, "publicar"));
        assertEquals(Estado.OCULTO, conteudo.transitar(Estado.VISIVEL, "ocultar"));
        assertEquals(Estado.ARQUIVADO, conteudo.transitar(Estado.VISIVEL, "arquivar"));
        assertEquals(Estado.OCULTO, conteudo.transitar(Estado.ARQUIVADO, "restaurar"));
        assertThrows(ErroDominio.class, () -> conteudo.transitar(Estado.ARQUIVADO, "publicar"));
    }
}
