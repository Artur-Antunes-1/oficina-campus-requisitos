package br.edu.oficinacampus.infraestrutura.persistencia.operacao;

import br.edu.oficinacampus.infraestrutura.persistencia.FichaJpa;
import jakarta.persistence.*;
import java.util.*;

@Entity(name="ProcedimentoOperacionalJpa") @Table(name="procedimentos")
public class ProcedimentoOperacionalJpa extends FichaJpa {
 @Column(name="titulo",nullable=false,length=100)
 public String titulo;
 @Column(name="finalidade",nullable=true,length=300)
 public String finalidade;
 @Column(name="passos",nullable=false,length=2000)
 public String passos;
 @Column(name="situacao",nullable=false,length=100)
 public String situacao;

    public ProcedimentoOperacionalJpa() { }
}
