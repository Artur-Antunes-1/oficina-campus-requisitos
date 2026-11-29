package br.edu.oficinacampus.dominio.recursos;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.Objects;

/** Raiz do agregado recurso de acessibilidade; valida seus próprios valores sem consultar outros cadastros. */
public record RecursoAcessibilidade(Controle controle, String nome, String categoria, String orientacao) implements Cadastro<RecursoAcessibilidade> {
    public RecursoAcessibilidade {
        Objects.requireNonNull(controle);
        nome = Validacao.texto("Nome", nome, 2, 80, true);
        categoria = Validacao.opcao("Categoria", categoria, "Visual", "Auditiva", "Mobilidade", "Comunicação", "Outra");
        orientacao = Validacao.texto("Orientação de utilização", orientacao, 1, 500, true);
    }
    public RecursoAcessibilidade comControle(Controle novo) { return new RecursoAcessibilidade(novo, nome, categoria, orientacao); }
}
