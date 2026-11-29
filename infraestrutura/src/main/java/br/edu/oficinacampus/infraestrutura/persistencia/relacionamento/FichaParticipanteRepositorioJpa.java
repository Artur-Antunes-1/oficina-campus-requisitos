package br.edu.oficinacampus.infraestrutura.persistencia.relacionamento;

import br.edu.oficinacampus.dominio.relacionamento.*;
import br.edu.oficinacampus.infraestrutura.persistencia.RepositorioJpa;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;

@Repository
public class FichaParticipanteRepositorioJpa extends RepositorioJpa<FichaParticipante, FichaParticipanteJpa> implements FichaParticipanteRepositorio {
    public FichaParticipanteRepositorioJpa() { super(FichaParticipanteJpa.class, FichaParticipanteJpa::new); }
    protected FichaParticipante dominio(FichaParticipanteJpa row) { return new FichaParticipante(row.controle(), row.nome, row.contato, row.area, row.observacoes); }
    protected void preencher(FichaParticipante agregado, FichaParticipanteJpa row) {
        row.nome = agregado.nome();
        row.contato = agregado.contato();
        row.area = agregado.area();
        row.observacoes = agregado.observacoes();
    }
}
