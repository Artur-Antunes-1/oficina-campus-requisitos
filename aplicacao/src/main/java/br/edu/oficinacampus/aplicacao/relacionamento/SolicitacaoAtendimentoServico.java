package br.edu.oficinacampus.aplicacao.relacionamento;

import br.edu.oficinacampus.dominio.relacionamento.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.dominio.compartilhado.PoliticaCiclo;

public final class SolicitacaoAtendimentoServico extends ServicoCadastro<SolicitacaoAtendimento> {
    public SolicitacaoAtendimentoServico(SolicitacaoAtendimentoRepositorio repositorio, Eventos eventos) {
        super(repositorio, eventos, "atendimentos", new PoliticaCiclo.Padrao());
    }
    protected java.util.List<String> valoresPesquisa(SolicitacaoAtendimento agregado) {
        return java.util.List.of(java.util.Objects.toString(agregado.assunto(), ""), java.util.Objects.toString(agregado.descricao(), ""), java.util.Objects.toString(agregado.categoria(), ""), java.util.Objects.toString(agregado.resposta(), ""));
    }
}
