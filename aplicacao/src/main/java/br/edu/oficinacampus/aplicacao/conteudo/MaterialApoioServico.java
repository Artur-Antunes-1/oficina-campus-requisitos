package br.edu.oficinacampus.aplicacao.conteudo;

import br.edu.oficinacampus.dominio.conteudo.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.dominio.compartilhado.PoliticaCiclo;

public final class MaterialApoioServico extends ServicoCadastro<MaterialApoio> {
    public MaterialApoioServico(MaterialApoioRepositorio repositorio, Eventos eventos) {
        super(repositorio, eventos, "materiais", new PoliticaCiclo.Conteudo());
    }
    protected java.util.List<String> valoresPesquisa(MaterialApoio agregado) {
        return java.util.List.of(java.util.Objects.toString(agregado.titulo(), ""), java.util.Objects.toString(agregado.endereco(), ""), java.util.Objects.toString(agregado.descricao(), ""));
    }
}
