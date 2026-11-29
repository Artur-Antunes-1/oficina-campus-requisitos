package br.edu.oficinacampus.dominio.conteudo;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.Objects;

/** Raiz do agregado guia de preparação; valida seus próprios valores sem consultar outros cadastros. */
public record GuiaPreparacao(Controle controle, String titulo, String resumo, String instrucoes) implements Cadastro<GuiaPreparacao> {
    public GuiaPreparacao {
        Objects.requireNonNull(controle);
        titulo = Validacao.texto("Título", titulo, 3, 100, true);
        resumo = Validacao.texto("Resumo", resumo, 0, 200, false);
        instrucoes = Validacao.texto("Instruções", instrucoes, 10, 4000, true);
    }
    public GuiaPreparacao comControle(Controle novo) { return new GuiaPreparacao(novo, titulo, resumo, instrucoes); }
}
