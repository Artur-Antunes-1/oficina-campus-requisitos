package br.edu.oficinacampus.aplicacao.operacao;

import br.edu.oficinacampus.dominio.operacao.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.dominio.compartilhado.PoliticaCiclo;

public final class TrilhaEstudoServico extends ServicoCadastro<TrilhaEstudo> {
    public TrilhaEstudoServico(TrilhaEstudoRepositorio repositorio, Eventos eventos) {
        super(repositorio, eventos, "trilhas", new PoliticaCiclo.Operacao());
    }
    protected java.util.List<String> valoresPesquisa(TrilhaEstudo agregado) {
        return java.util.List.of(java.util.Objects.toString(agregado.titulo(), ""), java.util.Objects.toString(agregado.objetivo(), ""), java.util.Objects.toString(agregado.etapas(), ""), java.util.Objects.toString(agregado.situacao(), ""));
    }
}
