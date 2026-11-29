package br.edu.oficinacampus.dominio.recursos;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.Objects;

/** Raiz do agregado kit de materiais; valida seus próprios valores sem consultar outros cadastros. */
public record KitMateriais(Controle controle, String nome, String finalidade, java.util.List<String> componentes) implements Cadastro<KitMateriais> {
    public KitMateriais {
        Objects.requireNonNull(controle);
        nome = Validacao.texto("Nome", nome, 2, 80, true);
        finalidade = Validacao.texto("Finalidade", finalidade, 0, 300, false);
        componentes = Validacao.componentes(componentes);
    }
    public KitMateriais comControle(Controle novo) { return new KitMateriais(novo, nome, finalidade, componentes); }
}
