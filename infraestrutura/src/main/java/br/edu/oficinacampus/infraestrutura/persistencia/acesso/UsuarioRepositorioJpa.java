package br.edu.oficinacampus.infraestrutura.persistencia.acesso;

import br.edu.oficinacampus.dominio.acesso.*;
import br.edu.oficinacampus.infraestrutura.persistencia.RepositorioJpa;
import org.springframework.stereotype.Repository;

@Repository
public class UsuarioRepositorioJpa extends RepositorioJpa<Usuario, UsuarioJpa> implements UsuarioRepositorio {
    public UsuarioRepositorioJpa() { super(UsuarioJpa.class, UsuarioJpa::new); }
    protected Usuario dominio(UsuarioJpa row) { return new Usuario(row.controle(), row.nome, row.email, row.papel, row.instrutor, row.telefone, row.profissao, row.senha, row.trocarSenha); }
    protected void preencher(Usuario agregado, UsuarioJpa row) {
        row.nome = agregado.nome();
        row.email = agregado.email();
        row.papel = agregado.papel();
        row.instrutor = agregado.instrutor();
        row.telefone = agregado.telefone();
        row.profissao = agregado.profissao();
        row.senha = agregado.senha();
        row.trocarSenha = agregado.trocarSenha();
    }
}
