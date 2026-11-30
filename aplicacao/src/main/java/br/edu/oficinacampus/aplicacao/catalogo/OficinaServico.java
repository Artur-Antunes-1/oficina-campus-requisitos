package br.edu.oficinacampus.aplicacao.catalogo;

import br.edu.oficinacampus.dominio.catalogo.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.dominio.compartilhado.PoliticaCiclo;
import br.edu.oficinacampus.dominio.compartilhado.Estado;
import java.util.List;

public final class OficinaServico extends ServicoCadastro<Oficina> {
    public OficinaServico(OficinaRepositorio repositorio, Eventos eventos) {
        super(repositorio, eventos, "oficinas", new PoliticaCiclo.PublicacaoOficina());
    }
    public List<OficinaPublica> publicadas() {
        return listar().stream()
            .filter(oficina -> oficina.controle().estado() == Estado.VISIVEL)
            .map(OficinaPublica::de)
            .toList();
    }
    protected java.util.List<String> valoresPesquisa(Oficina agregado) {
        return List.of(agregado.titulo(), agregado.apresentacao(), agregado.modalidade(),
            agregado.duracao().toString(), java.util.Objects.toString(agregado.categoria(), ""));
    }
}
