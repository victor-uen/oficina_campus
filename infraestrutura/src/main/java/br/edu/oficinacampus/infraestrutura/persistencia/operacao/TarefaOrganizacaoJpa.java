package br.edu.oficinacampus.infraestrutura.persistencia.operacao;

import br.edu.oficinacampus.infraestrutura.persistencia.FichaJpa;
import jakarta.persistence.*;
import java.util.*;

@Entity(name="TarefaOrganizacaoJpa") @Table(name="tarefas")
public class TarefaOrganizacaoJpa extends FichaJpa {
 @Column(name="titulo",nullable=false,length=100)
 public String titulo;
 @Column(name="instrucoes",nullable=true,length=1000)
 public String instrucoes;
 @Column(name="responsavel",nullable=true,length=100)
 public String responsavel;
 @Column(name="situacao",nullable=false,length=100)
 public String situacao;
 @Column(name="oficina_id",nullable=false,length=64)
 public String oficina;

    public TarefaOrganizacaoJpa() { }
}
