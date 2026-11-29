package br.edu.oficinacampus.infraestrutura.configuracao;

import br.edu.oficinacampus.aplicacao.acesso.*;
import br.edu.oficinacampus.aplicacao.compartilhada.Eventos;
import br.edu.oficinacampus.dominio.acesso.UsuarioRepositorio;
import br.edu.oficinacampus.dominio.cadastros.InstrutorRepositorio;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Monta o contexto Acesso: contas, codificação de senha (BCrypt) e o serviço de contas. */
@Configuration
public class AcessoConfiguracao {
    /** Codificador delegante do Spring Security: grava "{bcrypt}..." e reconhece outros formatos no futuro. */
    @Bean public PasswordEncoder codificadorDeSenhas() { return PasswordEncoderFactories.createDelegatingPasswordEncoder(); }
    @Bean public CodificadorSenha codificadorSenha(PasswordEncoder encoder) {
        return new CodificadorSenha() {
            public String codificar(String senha) { return encoder.encode(senha); }
            public boolean confere(String senha, String codificada) { return encoder.matches(senha, codificada); }
        };
    }
    @Bean public UsuarioServico usuariosServico(UsuarioRepositorio repositorio, Eventos eventos, InstrutorRepositorio instrutores, CodificadorSenha codificador) {
        return new UsuarioServico(repositorio, eventos, instrutores, codificador);
    }
}
