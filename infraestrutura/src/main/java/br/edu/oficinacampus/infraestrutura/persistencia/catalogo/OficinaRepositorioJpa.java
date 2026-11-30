package br.edu.oficinacampus.infraestrutura.persistencia.catalogo;

import br.edu.oficinacampus.dominio.catalogo.*;
import br.edu.oficinacampus.infraestrutura.catalogopublico.OutboxOficinas;
import br.edu.oficinacampus.infraestrutura.persistencia.RepositorioJpa;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class OficinaRepositorioJpa extends RepositorioJpa<Oficina, OficinaJpa> implements OficinaRepositorio {
    private final ObjectProvider<OutboxOficinas> outbox;

    public OficinaRepositorioJpa(ObjectProvider<OutboxOficinas> outbox) {
        super(OficinaJpa.class, OficinaJpa::new);
        this.outbox = outbox;
    }

    @Override
    @Transactional
    public Oficina salvar(Oficina oficina, boolean novo) {
        Oficina salva = super.salvar(oficina, novo);
        if (!novo) outbox.ifAvailable(eventos -> eventos.registrar(salva));
        return salva;
    }
    protected Oficina dominio(OficinaJpa row) {
        return new Oficina(row.controle(), row.titulo, row.apresentacao, row.modalidade, row.duracao, row.categoria);
    }
    protected void preencher(Oficina agregado, OficinaJpa row) {
        row.titulo = agregado.titulo();
        row.apresentacao = agregado.apresentacao();
        row.modalidade = agregado.modalidade();
        row.duracao = agregado.duracao();
        row.categoria = agregado.categoria();
    }
}
