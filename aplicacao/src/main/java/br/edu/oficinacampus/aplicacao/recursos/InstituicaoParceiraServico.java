package br.edu.oficinacampus.aplicacao.recursos;

import br.edu.oficinacampus.dominio.recursos.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.dominio.compartilhado.PoliticaCiclo;

public final class InstituicaoParceiraServico extends ServicoCadastro<InstituicaoParceira> {
    public InstituicaoParceiraServico(InstituicaoParceiraRepositorio repositorio, Eventos eventos) {
        super(repositorio, eventos, "parceiras", new PoliticaCiclo.Padrao());
    }
    protected java.util.List<String> valoresPesquisa(InstituicaoParceira agregado) {
        return java.util.List.of(java.util.Objects.toString(agregado.nome(), ""), java.util.Objects.toString(agregado.modalidade(), ""), java.util.Objects.toString(agregado.contato(), ""));
    }
}
