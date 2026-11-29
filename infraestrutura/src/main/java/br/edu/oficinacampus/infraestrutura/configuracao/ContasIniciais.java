package br.edu.oficinacampus.infraestrutura.configuracao;

import br.edu.oficinacampus.aplicacao.acesso.*;
import br.edu.oficinacampus.dominio.acesso.Usuario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Contas criadas ao iniciar. A organização não se cadastra pelo site:
 * <ul>
 *   <li>{@code campus.acesso.contas-de-exemplo=true} cria Marina, Beatriz e Lucas com as senhas do README (uso local e apresentação);</li>
 *   <li>sem contas de exemplo, {@code campus.acesso.admin.email} e {@code campus.acesso.admin.senha} criam a primeira conta de
 *       organização, que precisa trocar a senha no primeiro acesso.</li>
 * </ul>
 * Contas que já existem não são alteradas.
 */
@Component
public class ContasIniciais implements ApplicationRunner {
    private static final Logger LOG = LoggerFactory.getLogger(ContasIniciais.class);
    private final UsuarioServico contas;
    private final CodificadorSenha codificador;
    private final boolean exemplos;
    private final String adminEmail, adminSenha;
    public ContasIniciais(UsuarioServico contas, CodificadorSenha codificador,
                          @Value("${campus.acesso.contas-de-exemplo:false}") boolean exemplos,
                          @Value("${campus.acesso.admin.email:}") String adminEmail,
                          @Value("${campus.acesso.admin.senha:}") String adminSenha) {
        this.contas = contas; this.codificador = codificador; this.exemplos = exemplos; this.adminEmail = adminEmail; this.adminSenha = adminSenha;
    }
    @Override public void run(ApplicationArguments args) {
        if (exemplos) {
            garantir("Marina Castro", "marina@example.com", Usuario.ORGANIZACAO, "", "", "marina123", false);
            garantir("Beatriz Farias", "beatriz@example.com", Usuario.APOIO, "", "", "beatriz123", false);
            garantir("Lucas Costa", "lucas@example.com", Usuario.COMUNIDADE, "(81) 98888-0001", "Estudante de Sistemas", "lucas123", false);
        }
        boolean semOrganizacao = contas.listar().stream().noneMatch(u -> u.ativa() && Usuario.ORGANIZACAO.equals(u.papel()));
        if (semOrganizacao && !adminEmail.isBlank() && !adminSenha.isBlank()) garantir("Administração", adminEmail, Usuario.ORGANIZACAO, "", "", adminSenha, true);
        else if (semOrganizacao) LOG.warn("Nenhuma conta de organização ativa. Defina campus.acesso.admin.email e campus.acesso.admin.senha para criar a primeira.");
    }
    private void garantir(String nome, String email, String papel, String telefone, String profissao, String senha, boolean trocar) {
        if (contas.porEmail(email).isPresent()) return;
        contas.criar(c -> new Usuario(c, nome, email, papel, "", telefone, profissao, codificador.codificar(senha), trocar));
    }
}
