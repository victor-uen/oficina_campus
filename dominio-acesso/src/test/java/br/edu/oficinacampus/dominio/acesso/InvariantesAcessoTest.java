package br.edu.oficinacampus.dominio.acesso;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/** Constrói a conta diretamente: as regras não dependem do Spring Security nem do JSON da interface. */
class InvariantesAcessoTest {
    private static final String HASH = "{bcrypt}$2a$10$exemplo";
    private Usuario conta(String nome, String email, String papel, String instrutor, String telefone, String profissao, String senha) {
        return new Usuario(Controle.novo(Estado.ATIVO), nome, email, papel, instrutor, telefone, profissao, senha, false);
    }
    @Test void organizacaoEApoioNaoPrecisamDeTelefoneNemProfissao() {
        assertDoesNotThrow(() -> conta("Marina Castro", "marina@example.com", Usuario.ORGANIZACAO, null, null, null, HASH));
        assertDoesNotThrow(() -> conta("Beatriz Farias", "beatriz@example.com", Usuario.APOIO, "instrutores-0", "", "", HASH));
    }
    @Test void comunidadeExigeTelefoneEProfissao() {
        assertDoesNotThrow(() -> conta("Lucas Costa", "lucas@example.com", Usuario.COMUNIDADE, null, "(81) 98888-0001", "Estudante", HASH));
        assertThrows(ErroDominio.class, () -> conta("Lucas Costa", "lucas@example.com", Usuario.COMUNIDADE, null, null, "Estudante", HASH));
        assertThrows(ErroDominio.class, () -> conta("Lucas Costa", "lucas@example.com", Usuario.COMUNIDADE, null, "(81) 98888-0001", "", HASH));
        assertThrows(ErroDominio.class, () -> conta("Lucas Costa", "lucas@example.com", Usuario.COMUNIDADE, null, "telefone", "Estudante", HASH));
    }
    @Test void emailNormalizadoEPapelValido() {
        assertEquals("marina@example.com", conta("Marina Castro", "  Marina@Example.COM ", Usuario.ORGANIZACAO, null, null, null, HASH).email());
        assertThrows(ErroDominio.class, () -> conta("Marina Castro", "sem-arroba", Usuario.ORGANIZACAO, null, null, null, HASH));
        assertThrows(ErroDominio.class, () -> conta("Marina Castro", "marina@example.com", "Administrador", null, null, null, HASH));
        assertThrows(ErroDominio.class, () -> conta("x", "marina@example.com", Usuario.ORGANIZACAO, null, null, null, HASH));
    }
    @Test void somenteApoioLigaAoInstrutor() {
        assertThrows(ErroDominio.class, () -> conta("Marina Castro", "marina@example.com", Usuario.ORGANIZACAO, "instrutores-0", null, null, HASH));
        assertThrows(ErroDominio.class, () -> conta("Beatriz Farias", "beatriz@example.com", Usuario.APOIO, "duas palavras", null, null, HASH));
    }
    @Test void contaSempreTemSenhaCodificada() {
        assertThrows(ErroDominio.class, () -> conta("Marina Castro", "marina@example.com", Usuario.ORGANIZACAO, null, null, null, ""));
        Usuario u = conta("Marina Castro", "marina@example.com", Usuario.ORGANIZACAO, null, null, null, HASH).comSenha("{bcrypt}$2a$10$outra", true);
        assertTrue(u.trocarSenha());
        assertEquals("{bcrypt}$2a$10$outra", u.senha());
    }
    @Test void senhaEscolhidaSegueAPolitica() {
        assertEquals("campus2026", PoliticaSenha.exigir("campus2026", "lucas@example.com"));
        assertThrows(ErroDominio.class, () -> PoliticaSenha.exigir("curta1", "lucas@example.com"));
        assertThrows(ErroDominio.class, () -> PoliticaSenha.exigir("somenteletras", "lucas@example.com"));
        assertThrows(ErroDominio.class, () -> PoliticaSenha.exigir("12345678", "lucas@example.com"));
        assertThrows(ErroDominio.class, () -> PoliticaSenha.exigir(" campus2026", "lucas@example.com"));
        assertThrows(ErroDominio.class, () -> PoliticaSenha.exigir("lucas1@example.com", "lucas1@example.com"));
        assertThrows(ErroDominio.class, () -> PoliticaSenha.exigir(null, "lucas@example.com"));
    }
}
