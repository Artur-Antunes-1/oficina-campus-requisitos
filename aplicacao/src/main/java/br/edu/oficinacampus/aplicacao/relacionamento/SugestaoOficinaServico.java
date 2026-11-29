package br.edu.oficinacampus.aplicacao.relacionamento;

import br.edu.oficinacampus.dominio.relacionamento.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.dominio.compartilhado.PoliticaCiclo;

public final class SugestaoOficinaServico extends ServicoCadastro<SugestaoOficina> {
    public SugestaoOficinaServico(SugestaoOficinaRepositorio repositorio, Eventos eventos) {
        super(repositorio, eventos, "sugestoes", new PoliticaCiclo.Padrao());
    }
    protected java.util.List<String> valoresPesquisa(SugestaoOficina agregado) {
        return java.util.List.of(java.util.Objects.toString(agregado.titulo(), ""), java.util.Objects.toString(agregado.descricao(), ""), java.util.Objects.toString(agregado.justificativa(), ""), java.util.Objects.toString(agregado.publico(), ""));
    }
}
