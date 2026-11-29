package br.edu.oficinacampus.aplicacao.operacao;

import br.edu.oficinacampus.dominio.operacao.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.dominio.compartilhado.PoliticaCiclo;

public final class ProcedimentoOperacionalServico extends ServicoCadastro<ProcedimentoOperacional> {
    public ProcedimentoOperacionalServico(ProcedimentoOperacionalRepositorio repositorio, Eventos eventos) {
        super(repositorio, eventos, "procedimentos", new PoliticaCiclo.Operacao());
    }
    protected java.util.List<String> valoresPesquisa(ProcedimentoOperacional agregado) {
        return java.util.List.of(java.util.Objects.toString(agregado.titulo(), ""), java.util.Objects.toString(agregado.finalidade(), ""), java.util.Objects.toString(agregado.passos(), ""), java.util.Objects.toString(agregado.situacao(), ""));
    }
}
