package br.edu.oficinacampus.aplicacao.acesso;

import br.edu.oficinacampus.aplicacao.compartilhada.Eventos;
import br.edu.oficinacampus.dominio.acesso.*;
import br.edu.oficinacampus.dominio.cadastros.*;
import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/** Casos de uso das contas com repositórios em memória e um codificador falso (sem Spring). */
class ContasDeAcessoTest {
    static class Memoria<T extends Cadastro<T>> implements Repositorio<T> {
        final Map<String, T> dados = new LinkedHashMap<>();
        public Optional<T> buscar(String id) { return Optional.ofNullable(dados.get(id)); }
        public List<T> listar() { return List.copyOf(dados.values()); }
        public T salvar(T ficha, boolean novo) {
            var c = ficha.controle();
            T salvo = ficha.comControle(new Controle(c.id(), c.estado(), novo ? 0 : c.versao() + 1, c.criadoEm(), c.atualizadoEm()));
            dados.put(c.id(), salvo); return salvo;
        }
    }
    static class Contas extends Memoria<Usuario> implements UsuarioRepositorio { }
    static class Instrutores extends Memoria<Instrutor> implements InstrutorRepositorio { }
    /** "Codifica" invertendo o texto: suficiente para conferir que a senha nunca é guardada como veio. */
    static final CodificadorSenha CODIFICADOR = new CodificadorSenha() {
        public String codificar(String senha) { return "{teste}" + new StringBuilder(senha).reverse(); }
        public boolean confere(String senha, String codificada) { return codificar(senha).equals(codificada); }
    };
    final Contas contas = new Contas();
    final Instrutores instrutores = new Instrutores();
    final UsuarioServico servico = new UsuarioServico(contas, new Eventos(), instrutores, CODIFICADOR);
    private DadosConta equipe(String email, String papel, String instrutor) { return new DadosConta("Pessoa da Equipe", email, papel, instrutor, "", ""); }

    @Test void organizacaoCriaContaComSenhaProvisoriaCodificada() {
        ContaCriada c = servico.criarConta(equipe("paulo@example.com", Usuario.ORGANIZACAO, ""));
        assertEquals(10, c.senhaProvisoria().length());
        assertNotEquals(c.senhaProvisoria(), c.usuario().senha(), "a senha não é guardada em texto");
        assertTrue(CODIFICADOR.confere(c.senhaProvisoria(), c.usuario().senha()));
        assertTrue(c.usuario().trocarSenha());
        assertThrows(ErroDominio.class, () -> servico.criarConta(equipe("aluno@example.com", Usuario.COMUNIDADE, "")));
        assertThrows(ErroDominio.class, () -> servico.criarConta(equipe("PAULO@example.com", Usuario.APOIO, "")), "e-mail repetido");
    }
    @Test void apoioLigadoAUmInstrutorAtivo() {
        var ana = instrutores.salvar(new Instrutor(Controle.novo(Estado.ATIVO), "Ana Ribeiro", "Educadora.", "Programação", ""), true);
        var beatriz = servico.criarConta(equipe("bia@example.com", Usuario.APOIO, ana.controle().id())).usuario();
        assertEquals(ana.controle().id(), beatriz.instrutor());
        assertThrows(ErroDominio.class, () -> servico.criarConta(equipe("x@example.com", Usuario.APOIO, "inexistente")));
        instrutores.salvar(ana.comControle(ana.controle().atualizar(Estado.ARQUIVADO)), false);
        assertThrows(ErroDominio.class, () -> servico.criarConta(equipe("y@example.com", Usuario.APOIO, ana.controle().id())));
    }
    @Test void comunidadeEscolheASenhaETrocaDepois() {
        var lucas = servico.cadastrarComunidade(new DadosConta("Lucas Costa", "lucas@example.com", Usuario.ORGANIZACAO, "", "(81) 98888-0001", "Estudante"), "lucas123");
        assertEquals(Usuario.COMUNIDADE, lucas.papel(), "o portal sempre cria conta da comunidade");
        assertFalse(lucas.trocarSenha());
        assertThrows(ErroDominio.class, () -> servico.cadastrarComunidade(new DadosConta("Lia", "lia@example.com", "", "", "(81) 98888-0002", "Estudante"), "fraca"));
        assertThrows(ErroDominio.class, () -> servico.trocarSenha(lucas.controle().id(), "errada123", "nova2026x"));
        var trocada = servico.trocarSenha(lucas.controle().id(), "lucas123", "nova2026x");
        assertTrue(CODIFICADOR.confere("nova2026x", trocada.senha()));
        assertThrows(ErroDominio.class, () -> servico.redefinirSenha(lucas.controle().id(), trocada.controle().versao()), "comunidade troca pelo portal");
        assertThrows(ErroDominio.class, () -> servico.editarConta(lucas.controle().id(), trocada.controle().versao(), equipe("lucas@example.com", Usuario.APOIO, "")));
    }
    @Test void redefinirEEditarPreservamOuTrocamASenha() {
        var criada = servico.criarConta(equipe("carla@example.com", Usuario.APOIO, ""));
        var editada = servico.editarConta(criada.usuario().controle().id(), 0L, new DadosConta("Carla Nunes", "carla@example.com", Usuario.APOIO, "", "", "Professora"));
        assertEquals(criada.usuario().senha(), editada.senha(), "editar não muda a senha");
        var redefinida = servico.redefinirSenha(editada.controle().id(), editada.controle().versao());
        assertNotEquals(criada.senhaProvisoria(), redefinida.senhaProvisoria());
        assertTrue(CODIFICADOR.confere(redefinida.senhaProvisoria(), redefinida.usuario().senha()));
    }
    @Test void sempreRestaUmaContaDeOrganizacaoAtiva() {
        var marina = servico.criarConta(equipe("marina@example.com", Usuario.ORGANIZACAO, "")).usuario();
        assertThrows(ErroDominio.class, () -> servico.transitar(marina.controle().id(), 0L, "arquivar"));
        assertThrows(ErroDominio.class, () -> servico.editarConta(marina.controle().id(), 0L, equipe("marina@example.com", Usuario.APOIO, "")));
        var paulo = servico.criarConta(equipe("paulo@example.com", Usuario.ORGANIZACAO, "")).usuario();
        assertEquals(Estado.ARQUIVADO, servico.transitar(marina.controle().id(), 0L, "arquivar").controle().estado());
        assertThrows(ErroDominio.class, () -> servico.transitar(paulo.controle().id(), 0L, "arquivar"));
    }
}
