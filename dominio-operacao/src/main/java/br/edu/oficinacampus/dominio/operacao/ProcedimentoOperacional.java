package br.edu.oficinacampus.dominio.operacao;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.Objects;

/** Raiz do agregado procedimento; valida seus próprios valores sem consultar outros cadastros. */
public record ProcedimentoOperacional(Controle controle, String titulo, String finalidade, String passos, String situacao) implements Cadastro<ProcedimentoOperacional> {
    public ProcedimentoOperacional {
        Objects.requireNonNull(controle);
        titulo = Validacao.texto("Título", titulo, 3, 100, true);
        finalidade = Validacao.texto("Finalidade", finalidade, 0, 300, false);
        passos = Validacao.texto("Passos", passos, 1, 2000, true);
        situacao = Validacao.opcao("Situação", situacao, "Rascunho", "Disponível");
    }
    public ProcedimentoOperacional comControle(Controle novo) { return new ProcedimentoOperacional(novo, titulo, finalidade, passos, situacao); }
}
