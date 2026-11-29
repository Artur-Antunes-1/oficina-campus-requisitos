package br.edu.oficinacampus.infraestrutura.persistencia.relacionamento;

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

    public SugestaoOficinaJpa() { }
}
