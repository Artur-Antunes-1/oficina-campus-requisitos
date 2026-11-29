package br.edu.oficinacampus.aplicacao.operacao;

import br.edu.oficinacampus.dominio.operacao.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.dominio.compartilhado.PoliticaCiclo;

public final class OcorrenciaOperacionalServico extends ServicoCadastro<OcorrenciaOperacional> {
    public OcorrenciaOperacionalServico(OcorrenciaOperacionalRepositorio repositorio, Eventos eventos) {
        super(repositorio, eventos, "ocorrencias", new PoliticaCiclo.Operacao());
    }
    protected java.util.List<String> valoresPesquisa(OcorrenciaOperacional agregado) {
        return java.util.List.of(java.util.Objects.toString(agregado.titulo(), ""), java.util.Objects.toString(agregado.descricao(), ""), java.util.Objects.toString(agregado.local(), ""), java.util.Objects.toString(agregado.situacao(), ""));
    }
}
