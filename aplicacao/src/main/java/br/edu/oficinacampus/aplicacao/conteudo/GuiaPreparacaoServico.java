package br.edu.oficinacampus.aplicacao.conteudo;

import br.edu.oficinacampus.dominio.conteudo.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.dominio.compartilhado.PoliticaCiclo;

public final class GuiaPreparacaoServico extends ServicoCadastro<GuiaPreparacao> {
    public GuiaPreparacaoServico(GuiaPreparacaoRepositorio repositorio, Eventos eventos) {
        super(repositorio, eventos, "guias", new PoliticaCiclo.Conteudo());
    }
    protected java.util.List<String> valoresPesquisa(GuiaPreparacao agregado) {
        return java.util.List.of(java.util.Objects.toString(agregado.titulo(), ""), java.util.Objects.toString(agregado.resumo(), ""), java.util.Objects.toString(agregado.instrucoes(), ""));
    }
}
