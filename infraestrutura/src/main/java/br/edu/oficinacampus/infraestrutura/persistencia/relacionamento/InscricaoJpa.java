package br.edu.oficinacampus.infraestrutura.persistencia.relacionamento;

import br.edu.oficinacampus.infraestrutura.persistencia.FichaJpa;
import jakarta.persistence.*;
import java.util.*;

@Entity(name="InscricaoJpa") @Table(name="inscricoes")
public class InscricaoJpa extends FichaJpa {
 @Column(name="nome",nullable=false,length=100)
 public String nome;
 @Column(name="email",nullable=false,length=254)
 public String email;
 @Column(name="telefone",nullable=false,length=20)
 public String telefone;
 @Column(name="profissao",nullable=false,length=100)
 public String profissao;
 @Column(name="oficina_id",nullable=false,length=64)
 public String oficina;
 @Column(name="situacao",nullable=true,length=100)
 public String situacao;
 @Column(name="usuario",nullable=true,length=64)
 public String usuario;
 @Column(name="participante_id",nullable=true,length=64)
 public String participante;

    public InscricaoJpa() { }
}
