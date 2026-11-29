package br.edu.oficinacampus.aplicacao.relacionamento;

import br.edu.oficinacampus.dominio.relacionamento.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.dominio.compartilhado.PoliticaCiclo;

public final class FichaParticipanteServico extends ServicoCadastro<FichaParticipante> {
    public FichaParticipanteServico(FichaParticipanteRepositorio repositorio, Eventos eventos) {
        super(repositorio, eventos, "participantes", new PoliticaCiclo.Padrao());
    }
    protected java.util.List<String> valoresPesquisa(FichaParticipante agregado) {
        return java.util.List.of(java.util.Objects.toString(agregado.nome(), ""), java.util.Objects.toString(agregado.contato(), ""), java.util.Objects.toString(agregado.area(), ""), java.util.Objects.toString(agregado.observacoes(), ""));
    }
}
