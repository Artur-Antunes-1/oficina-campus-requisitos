package br.edu.oficinacampus.infraestrutura.persistencia.relacionamento;

import br.edu.oficinacampus.dominio.relacionamento.*;
import br.edu.oficinacampus.infraestrutura.persistencia.RepositorioJpa;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;

@Repository
public class SugestaoOficinaRepositorioJpa extends RepositorioJpa<SugestaoOficina, SugestaoOficinaJpa> implements SugestaoOficinaRepositorio {
    public SugestaoOficinaRepositorioJpa() { super(SugestaoOficinaJpa.class, SugestaoOficinaJpa::new); }
    protected SugestaoOficina dominio(SugestaoOficinaJpa row) { return new SugestaoOficina(row.controle(), row.titulo, row.descricao, row.justificativa, row.publico); }
    protected void preencher(SugestaoOficina agregado, SugestaoOficinaJpa row) {
        row.titulo = agregado.titulo();
        row.descricao = agregado.descricao();
        row.justificativa = agregado.justificativa();
        row.publico = agregado.publico();
    }
}
