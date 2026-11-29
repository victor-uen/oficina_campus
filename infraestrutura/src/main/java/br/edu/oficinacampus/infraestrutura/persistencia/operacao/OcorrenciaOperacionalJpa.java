package br.edu.oficinacampus.infraestrutura.persistencia.operacao;

import br.edu.oficinacampus.infraestrutura.persistencia.FichaJpa;
import jakarta.persistence.*;
import java.util.*;

@Entity(name="OcorrenciaOperacionalJpa") @Table(name="ocorrencias")
public class OcorrenciaOperacionalJpa extends FichaJpa {
 @Column(name="titulo",nullable=false,length=100)
 public String titulo;
 @Column(name="descricao",nullable=false,length=1000)
 public String descricao;
 @Column(name="local",nullable=true,length=150)
 public String local;
 @Column(name="situacao",nullable=false,length=100)
 public String situacao;
 @Column(name="oficina_id",nullable=false,length=64)
 public String oficina;

    public OcorrenciaOperacionalJpa() { }
}
