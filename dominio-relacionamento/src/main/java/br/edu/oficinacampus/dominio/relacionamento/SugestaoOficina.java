package br.edu.oficinacampus.dominio.relacionamento;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.Objects;

/** Raiz do agregado sugestão; valida seus próprios valores sem consultar outros cadastros. */
public record SugestaoOficina(Controle controle, String titulo, String descricao, String justificativa, String publico) implements Cadastro<SugestaoOficina> {
    public SugestaoOficina {
        Objects.requireNonNull(controle);
        titulo = Validacao.linha("Título", titulo, 5, 100, true);
        descricao = Validacao.texto("Descrição", descricao, 10, 500, true);
        justificativa = Validacao.texto("Justificativa", justificativa, 10, 500, true);
        publico = Validacao.opcao("Público pretendido", publico, "Iniciantes", "Intermediários", "Público geral");
    }
    public SugestaoOficina comControle(Controle novo) { return new SugestaoOficina(novo, titulo, descricao, justificativa, publico); }
}
