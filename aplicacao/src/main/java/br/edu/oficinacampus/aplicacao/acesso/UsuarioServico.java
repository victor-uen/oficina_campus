package br.edu.oficinacampus.aplicacao.acesso;

import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.dominio.acesso.*;
import br.edu.oficinacampus.dominio.cadastros.InstrutorRepositorio;
import br.edu.oficinacampus.dominio.compartilhado.*;
import java.security.SecureRandom;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Contas de acesso. A organização cria contas de organização e de apoio com uma senha provisória;
 * Lucas cria a própria conta da comunidade no portal. Arquivar desativa a conta e restaurar reativa.
 */
public final class UsuarioServico extends ServicoCadastro<Usuario> {
    private static final String LETRAS = "abcdefghjkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private final UsuarioRepositorio repositorio;
    private final InstrutorRepositorio instrutores;
    private final CodificadorSenha codificador;
    private final SecureRandom sorteio = new SecureRandom();
    public UsuarioServico(UsuarioRepositorio repositorio, Eventos eventos, InstrutorRepositorio instrutores, CodificadorSenha codificador) {
        super(repositorio, eventos, "usuarios", new PoliticaCiclo.Padrao());
        this.repositorio = repositorio; this.instrutores = instrutores; this.codificador = codificador;
    }
    /** Criação pela organização: somente contas de organização e de apoio, com senha provisória. */
    public ContaCriada criarConta(DadosConta dados) {
        if (Usuario.COMUNIDADE.equals(dados.papel())) throw ErroDominio.validacao("Contas da comunidade são criadas pelo próprio aluno no portal.");
        String provisoria = senhaProvisoria();
        Usuario criada = criar(c -> montar(c, dados, codificador.codificar(provisoria), true));
        return new ContaCriada(criada, provisoria);
    }
    /** Cadastro feito por Lucas no portal: sempre uma conta da comunidade, com a senha escolhida por ele. */
    public Usuario cadastrarComunidade(DadosConta dados, String senha) {
        var comunidade = new DadosConta(dados.nome(), dados.email(), Usuario.COMUNIDADE, "", dados.telefone(), dados.profissao());
        PoliticaSenha.exigir(senha, dados.email());
        return criar(c -> montar(c, comunidade, codificador.codificar(senha), false));
    }
    /** Edição pela organização; a senha e a obrigação de trocá-la são preservadas. */
    public Usuario editarConta(String id, Long versao, DadosConta dados) {
        return editar(id, versao, c -> {
            Usuario atual = consultar(id);
            return montar(c, dados, atual.senha(), atual.trocarSenha());
        });
    }
    /** Nova senha provisória, gerada pela organização; a pessoa troca no próximo acesso. */
    public ContaCriada redefinirSenha(String id, Long versao) {
        String provisoria = senhaProvisoria();
        Usuario alterada = alterar(id, versao, atual -> {
            if (!atual.ativa()) throw ErroDominio.conflito("Reative a conta antes de redefinir a senha.");
            if (atual.daComunidade()) throw ErroDominio.conflito("Contas da comunidade trocam a senha pelo próprio portal.");
            return atual.comSenha(codificador.codificar(provisoria), true).comControle(atual.controle().atualizar(atual.controle().estado()));
        });
        return new ContaCriada(alterada, provisoria);
    }
    /** Troca feita pela própria pessoa: confere a senha atual e libera a obrigação de trocar. */
    public Usuario trocarSenha(String id, String atualInformada, String nova) {
        Usuario atual = consultar(id);
        if (!atual.ativa()) throw ErroDominio.conflito("Esta conta está desativada.");
        if (atualInformada == null || !codificador.confere(atualInformada, atual.senha())) throw ErroDominio.validacao("A senha atual não confere.");
        PoliticaSenha.exigir(nova, atual.email());
        if (nova.equals(atualInformada)) throw ErroDominio.validacao("Escolha uma senha diferente da atual.");
        return alterar(id, atual.controle().versao(), u -> u.comSenha(codificador.codificar(nova), false).comControle(u.controle().atualizar(u.controle().estado())));
    }
    /** Conta pelo e-mail, usada pelo login. */
    public java.util.Optional<Usuario> porEmail(String email) { return repositorio.buscarPorEmail(email); }
    @Override
    protected void conferir(Usuario nova, Usuario anterior) {
        repositorio.buscarPorEmail(nova.email()).filter(u -> !u.controle().id().equals(nova.controle().id()))
            .ifPresent(u -> { throw ErroDominio.conflito("Já existe uma conta com este e-mail."); });
        if (anterior != null && anterior.daComunidade() != nova.daComunidade())
            throw ErroDominio.conflito(anterior.daComunidade() ? "Uma conta da comunidade não muda de papel." : "Contas da organização e de apoio não viram contas da comunidade.");
        if (anterior != null && Usuario.ORGANIZACAO.equals(anterior.papel()) && !Usuario.ORGANIZACAO.equals(nova.papel())) exigirOutraOrganizacao(anterior);
        if (!nova.instrutor().isEmpty() && (anterior == null || !nova.instrutor().equals(anterior.instrutor()))) {
            var instrutor = instrutores.buscar(nova.instrutor()).orElseThrow(() -> ErroDominio.validacao("Instrutor não encontrado. Escolha um instrutor do cadastro."));
            if (instrutor.controle().estado() != Estado.ATIVO) throw ErroDominio.conflito("O instrutor escolhido está arquivado.");
        }
    }
    @Override
    protected void conferirTransicao(Usuario nova, Usuario anterior) {
        if (!nova.ativa() && anterior.ativa() && Usuario.ORGANIZACAO.equals(anterior.papel())) exigirOutraOrganizacao(anterior);
    }
    /** Sempre resta pelo menos uma conta de organização ativa. */
    private void exigirOutraOrganizacao(Usuario saindo) {
        boolean outra = listar().stream().anyMatch(u -> u.ativa() && Usuario.ORGANIZACAO.equals(u.papel()) && !u.controle().id().equals(saindo.controle().id()));
        if (!outra) throw ErroDominio.conflito("Mantenha pelo menos uma conta de organização ativa.");
    }
    private Usuario montar(Controle c, DadosConta d, String senha, boolean trocar) {
        return new Usuario(c, d.nome(), d.email(), d.papel(), d.instrutor(), d.telefone(), d.profissao(), senha, trocar);
    }
    private String senhaProvisoria() {
        StringBuilder s = new StringBuilder();
        while (s.length() < 10) s.append(LETRAS.charAt(sorteio.nextInt(LETRAS.length())));
        s.setCharAt(sorteio.nextInt(5), (char) ('2' + sorteio.nextInt(8)));
        return s.toString();
    }
    protected List<String> valoresPesquisa(Usuario agregado) {
        return List.of(Objects.toString(agregado.nome(), ""), Objects.toString(agregado.email(), ""), Objects.toString(agregado.papel(), ""));
    }
}
