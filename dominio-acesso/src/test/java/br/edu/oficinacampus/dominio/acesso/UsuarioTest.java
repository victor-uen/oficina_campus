package br.edu.oficinacampus.dominio.acesso;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Agregado do contexto Acesso. As regras não dependem do Spring Security. */
@DisplayName("Agregado Usuário (conta de acesso)")
class UsuarioTest {
    private static final String HASH = "{bcrypt}$2a$10$exemplo";
    static Usuario conta(String nome, String email, String papel, String instrutor, String telefone, String profissao, String senha) {
        return new Usuario(Controle.novo(Estado.ATIVO), nome, email, papel, instrutor, telefone, profissao, senha, false);
    }
    @Test @DisplayName("contas de organização e de apoio não precisam de telefone nem profissão")
    void equipe() {
        assertDoesNotThrow(() -> conta("Marina Castro", "marina@example.com", Usuario.ORGANIZACAO, null, null, null, HASH));
        assertDoesNotThrow(() -> conta("Beatriz Farias", "beatriz@example.com", Usuario.APOIO, "instrutores-0", "", "", HASH));
    }
    @Test @DisplayName("conta da comunidade exige telefone e profissão")
    void comunidade() {
        assertDoesNotThrow(() -> conta("Lucas Costa", "lucas@example.com", Usuario.COMUNIDADE, null, "(81) 98888-0001", "Estudante", HASH));
        assertThrows(ErroDominio.class, () -> conta("Lucas Costa", "lucas@example.com", Usuario.COMUNIDADE, null, null, "Estudante", HASH));
        assertThrows(ErroDominio.class, () -> conta("Lucas Costa", "lucas@example.com", Usuario.COMUNIDADE, null, "(81) 98888-0001", "", HASH));
    }
    @Test @DisplayName("o e-mail é guardado em minúsculas e o papel é um dos três perfis")
    void emailEPapel() {
        assertEquals("marina@example.com", conta("Marina Castro", "  Marina@Example.COM ", Usuario.ORGANIZACAO, null, null, null, HASH).email());
        assertThrows(ErroDominio.class, () -> conta("Marina Castro", "sem-arroba", Usuario.ORGANIZACAO, null, null, null, HASH));
        assertThrows(ErroDominio.class, () -> conta("Marina Castro", "marina@example.com", "Administrador", null, null, null, HASH));
    }
    @Test @DisplayName("só contas de apoio são ligadas a um instrutor")
    void instrutor() {
        var erro = assertThrows(ErroDominio.class, () -> conta("Marina Castro", "marina@example.com", Usuario.ORGANIZACAO, "instrutores-0", null, null, HASH));
        assertEquals("Somente contas de apoio são ligadas a um instrutor.", erro.getMessage());
    }
    @Test @DisplayName("toda conta tem senha; a troca registra se é provisória")
    void senha() {
        assertThrows(ErroDominio.class, () -> conta("Marina Castro", "marina@example.com", Usuario.ORGANIZACAO, null, null, null, ""));
        Usuario u = conta("Marina Castro", "marina@example.com", Usuario.ORGANIZACAO, null, null, null, HASH).comSenha("{bcrypt}$2a$10$outra", true);
        assertTrue(u.trocarSenha());
        assertEquals("{bcrypt}$2a$10$outra", u.senha());
    }
    @Test @DisplayName("conta arquivada deixa de estar ativa")
    void ativa() {
        Usuario u = conta("Lucas Costa", "lucas@example.com", Usuario.COMUNIDADE, null, "(81) 98888-0001", "Estudante", HASH);
        assertTrue(u.ativa());
        assertTrue(u.daComunidade());
        assertFalse(u.comControle(u.controle().atualizar(Estado.ARQUIVADO)).ativa());
    }
}
