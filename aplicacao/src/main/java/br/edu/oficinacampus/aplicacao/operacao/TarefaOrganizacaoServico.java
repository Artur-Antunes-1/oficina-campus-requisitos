package br.edu.oficinacampus.aplicacao.operacao;

import br.edu.oficinacampus.dominio.operacao.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.dominio.compartilhado.PoliticaCiclo;

public final class TarefaOrganizacaoServico extends ServicoCadastro<TarefaOrganizacao> {
    public TarefaOrganizacaoServico(TarefaOrganizacaoRepositorio repositorio, Eventos eventos) {
        super(repositorio, eventos, "tarefas", new PoliticaCiclo.Operacao());
    }
    protected java.util.List<String> valoresPesquisa(TarefaOrganizacao agregado) {
        return java.util.List.of(java.util.Objects.toString(agregado.titulo(), ""), java.util.Objects.toString(agregado.instrucoes(), ""), java.util.Objects.toString(agregado.responsavel(), ""), java.util.Objects.toString(agregado.situacao(), ""));
    }
}
