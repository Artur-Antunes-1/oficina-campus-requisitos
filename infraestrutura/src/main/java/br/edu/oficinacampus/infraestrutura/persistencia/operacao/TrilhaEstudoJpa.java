package br.edu.oficinacampus.infraestrutura.persistencia.operacao;

import br.edu.oficinacampus.infraestrutura.persistencia.FichaJpa;
import jakarta.persistence.*;
import java.util.*;

@Entity(name="TrilhaEstudoJpa") @Table(name="trilhas")
public class TrilhaEstudoJpa extends FichaJpa {
 @Column(name="titulo",nullable=false,length=100)
 public String titulo;
 @Column(name="objetivo",nullable=true,length=300)
 public String objetivo;
 @Column(name="etapas",nullable=false,length=2000)
 public String etapas;
 @Column(name="situacao",nullable=false,length=100)
 public String situacao;

    public TrilhaEstudoJpa() { }
}
