package br.edu.oficinacampus.infraestrutura.persistencia.recursos;

import br.edu.oficinacampus.infraestrutura.persistencia.FichaJpa;
import jakarta.persistence.*;
import java.util.*;

@Entity(name="InstituicaoParceiraJpa") @Table(name="parceiras")
public class InstituicaoParceiraJpa extends FichaJpa {
 @Column(name="nome",nullable=false,length=120)
 public String nome;
 @Column(name="modalidade",nullable=false,length=100)
 public String modalidade;
 @Column(name="contato",nullable=true,length=300)
 public String contato;

    public InstituicaoParceiraJpa() { }
}
