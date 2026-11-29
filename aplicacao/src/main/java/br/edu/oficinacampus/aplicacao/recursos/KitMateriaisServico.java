package br.edu.oficinacampus.aplicacao.recursos;

import br.edu.oficinacampus.dominio.recursos.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.dominio.compartilhado.PoliticaCiclo;

public final class KitMateriaisServico extends ServicoCadastro<KitMateriais> {
    public KitMateriaisServico(KitMateriaisRepositorio repositorio, Eventos eventos) {
        super(repositorio, eventos, "kits", new PoliticaCiclo.Padrao());
    }
    protected java.util.List<String> valoresPesquisa(KitMateriais agregado) {
        return java.util.List.of(java.util.Objects.toString(agregado.nome(), ""), java.util.Objects.toString(agregado.finalidade(), ""), java.util.Objects.toString(agregado.componentes(), ""));
    }
}
