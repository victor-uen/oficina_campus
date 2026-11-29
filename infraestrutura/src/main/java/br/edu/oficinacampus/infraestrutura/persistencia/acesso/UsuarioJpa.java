package br.edu.oficinacampus.infraestrutura.persistencia.acesso;

import br.edu.oficinacampus.infraestrutura.persistencia.FichaJpa;
import jakarta.persistence.*;

/** Conta de acesso. A coluna {@code senha} guarda somente o resultado do PasswordEncoder. */
@Entity(name="UsuarioJpa") @Table(name="usuarios", uniqueConstraints=@UniqueConstraint(name="uk_usuarios_email", columnNames="email"))
public class UsuarioJpa extends FichaJpa {
 @Column(name="nome",nullable=false,length=100)
 public String nome;
 @Column(name="email",nullable=false,length=254)
 public String email;
 @Column(name="papel",nullable=false,length=20)
 public String papel;
 @Column(name="instrutor_id",nullable=true,length=64)
 public String instrutor;
 @Column(name="telefone",nullable=true,length=20)
 public String telefone;
 @Column(name="profissao",nullable=true,length=100)
 public String profissao;
 @Column(name="senha",nullable=false,length=200)
 public String senha;
 @Column(name="trocar_senha",nullable=false)
 public boolean trocarSenha;

    public UsuarioJpa() { }
}
