package br.edu.oficinacampus.infraestrutura.persistencia.operacao;

import br.edu.oficinacampus.dominio.operacao.*;
import br.edu.oficinacampus.infraestrutura.persistencia.RepositorioJpa;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;

@Repository
public class TrilhaEstudoRepositorioJpa extends RepositorioJpa<TrilhaEstudo, TrilhaEstudoJpa> implements TrilhaEstudoRepositorio {
    public TrilhaEstudoRepositorioJpa() { super(TrilhaEstudoJpa.class, TrilhaEstudoJpa::new); }
    protected TrilhaEstudo dominio(TrilhaEstudoJpa row) { return new TrilhaEstudo(row.controle(), row.titulo, row.objetivo, row.etapas, row.situacao); }
    protected void preencher(TrilhaEstudo agregado, TrilhaEstudoJpa row) {
        row.titulo = agregado.titulo();
        row.objetivo = agregado.objetivo();
        row.etapas = agregado.etapas();
        row.situacao = agregado.situacao();
    }
}
