package br.edu.oficinacampus.aplicacao.recursos;

import br.edu.oficinacampus.dominio.recursos.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.dominio.compartilhado.PoliticaCiclo;

public final class FichaEquipamentoServico extends ServicoCadastro<FichaEquipamento> {
    public FichaEquipamentoServico(FichaEquipamentoRepositorio repositorio, Eventos eventos) {
        super(repositorio, eventos, "equipamentos", new PoliticaCiclo.Padrao());
    }
    protected java.util.List<String> valoresPesquisa(FichaEquipamento agregado) {
        return java.util.List.of(java.util.Objects.toString(agregado.nome(), ""), java.util.Objects.toString(agregado.tipo(), ""), java.util.Objects.toString(agregado.instrucoes(), ""));
    }
}
