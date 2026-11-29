package br.edu.oficinacampus.dominio.operacao;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.Objects;

/** Raiz do agregado trilha de estudo; valida seus próprios valores sem consultar outros cadastros. */
public record TrilhaEstudo(Controle controle, String titulo, String objetivo, String etapas, String situacao) implements Cadastro<TrilhaEstudo> {
    public TrilhaEstudo {
        Objects.requireNonNull(controle);
        titulo = Validacao.texto("Título", titulo, 3, 100, true);
        objetivo = Validacao.texto("Objetivo", objetivo, 0, 300, false);
        etapas = Validacao.texto("Etapas", etapas, 1, 2000, true);
        situacao = Validacao.opcao("Situação", situacao, "Rascunho", "Disponível");
    }
    public TrilhaEstudo comControle(Controle novo) { return new TrilhaEstudo(novo, titulo, objetivo, etapas, situacao); }
}
