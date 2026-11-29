package br.edu.oficinacampus.aplicacao.recursos;

import br.edu.oficinacampus.dominio.recursos.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.dominio.compartilhado.PoliticaCiclo;

public final class RecursoAcessibilidadeServico extends ServicoCadastro<RecursoAcessibilidade> {
    public RecursoAcessibilidadeServico(RecursoAcessibilidadeRepositorio repositorio, Eventos eventos) {
        super(repositorio, eventos, "acessibilidade", new PoliticaCiclo.Padrao());
    }
    protected java.util.List<String> valoresPesquisa(RecursoAcessibilidade agregado) {
        return java.util.List.of(java.util.Objects.toString(agregado.nome(), ""), java.util.Objects.toString(agregado.categoria(), ""), java.util.Objects.toString(agregado.orientacao(), ""));
    }
}
