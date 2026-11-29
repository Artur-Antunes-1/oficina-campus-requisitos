package br.edu.oficinacampus.aplicacao.relacionamento;

import br.edu.oficinacampus.dominio.relacionamento.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.dominio.compartilhado.PoliticaCiclo;

public final class AvaliacaoExperienciaServico extends ServicoCadastro<AvaliacaoExperiencia> {
    public AvaliacaoExperienciaServico(AvaliacaoExperienciaRepositorio repositorio, Eventos eventos) {
        super(repositorio, eventos, "avaliacoes", new PoliticaCiclo.Padrao());
    }
    protected java.util.List<String> valoresPesquisa(AvaliacaoExperiencia agregado) {
        return java.util.List.of(java.util.Objects.toString(agregado.nota(), ""), java.util.Objects.toString(agregado.aspecto(), ""), java.util.Objects.toString(agregado.comentario(), ""), java.util.Objects.toString(agregado.nome(), ""));
    }
}
