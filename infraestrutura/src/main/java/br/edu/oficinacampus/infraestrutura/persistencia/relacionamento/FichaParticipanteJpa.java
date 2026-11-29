package br.edu.oficinacampus.infraestrutura.persistencia.relacionamento;

import br.edu.oficinacampus.infraestrutura.persistencia.FichaJpa;
import jakarta.persistence.*;
import java.util.*;

@Entity(name="FichaParticipanteJpa") @Table(name="participantes")
public class FichaParticipanteJpa extends FichaJpa {
 @Column(name="nome",nullable=false,length=100)
 public String nome;
 @Column(name="contato",nullable=false,length=120)
 public String contato;
 @Column(name="area",nullable=false,length=100)
 public String area;
 @Column(name="observacoes",nullable=true,length=500)
 public String observacoes;

    public FichaParticipanteJpa() { }
}
