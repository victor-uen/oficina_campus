package br.edu.oficinacampus.infraestrutura.persistencia.operacao;

import br.edu.oficinacampus.infraestrutura.persistencia.FichaJpa;
import jakarta.persistence.*;
import java.util.*;

@Entity(name="SugestaoOficinaJpa") @Table(name="sugestoes")
public class SugestaoOficinaJpa extends FichaJpa {
 @Column(name="titulo",nullable=false,length=100)
 public String titulo;
 @Column(name="descricao",nullable=false,length=500)
 public String descricao;
 @Column(name="justificativa",nullable=false,length=500)
 public String justificativa;
 @Column(name="publico",nullable=false,length=100)
 public String publico;

 @Column(name="situacao",nullable=true,length=100)
 public String situacao;
 @Column(name="resposta",nullable=true,length=1000)
 public String resposta;
 @Column(name="usuario",nullable=true,length=64)
 public String usuario;

    public SugestaoOficinaJpa() { }
}
