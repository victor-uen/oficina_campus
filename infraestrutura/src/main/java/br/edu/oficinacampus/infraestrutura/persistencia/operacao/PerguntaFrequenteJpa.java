package br.edu.oficinacampus.infraestrutura.persistencia.operacao;

import br.edu.oficinacampus.infraestrutura.persistencia.FichaJpa;
import jakarta.persistence.*;
import java.util.*;

@Entity(name="PerguntaFrequenteJpa") @Table(name="faq")
public class PerguntaFrequenteJpa extends FichaJpa {
 @Column(name="pergunta",nullable=false,length=200)
 public String pergunta;
 @Column(name="resposta",nullable=false,length=2000)
 public String resposta;
 @Column(name="assunto",nullable=true,length=50)
 public String assunto;

    public PerguntaFrequenteJpa() { }
}
