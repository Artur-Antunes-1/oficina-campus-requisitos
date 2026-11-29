package br.edu.oficinacampus.infraestrutura.persistencia.operacao;

import br.edu.oficinacampus.dominio.operacao.*;
import br.edu.oficinacampus.infraestrutura.persistencia.RepositorioJpa;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;

@Repository
public class ProcedimentoOperacionalRepositorioJpa extends RepositorioJpa<ProcedimentoOperacional, ProcedimentoOperacionalJpa> implements ProcedimentoOperacionalRepositorio {
    public ProcedimentoOperacionalRepositorioJpa() { super(ProcedimentoOperacionalJpa.class, ProcedimentoOperacionalJpa::new); }
    protected ProcedimentoOperacional dominio(ProcedimentoOperacionalJpa row) { return new ProcedimentoOperacional(row.controle(), row.titulo, row.finalidade, row.passos, row.situacao); }
    protected void preencher(ProcedimentoOperacional agregado, ProcedimentoOperacionalJpa row) {
        row.titulo = agregado.titulo();
        row.finalidade = agregado.finalidade();
        row.passos = agregado.passos();
        row.situacao = agregado.situacao();
    }
}
