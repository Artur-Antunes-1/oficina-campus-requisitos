package br.edu.oficinacampus.dominio.relacionamento;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.Objects;

/** Raiz do agregado avaliação; valida seus próprios valores sem consultar outros cadastros. */
public record AvaliacaoExperiencia(Controle controle, Integer nota, String aspecto, String comentario, String nome) implements Cadastro<AvaliacaoExperiencia> {
    public AvaliacaoExperiencia {
        Objects.requireNonNull(controle);
        nota = Validacao.inteiro("Nota", nota, 1, 5, true);
        aspecto = Validacao.opcao("Aspecto", aspecto, "Facilidade de uso", "Clareza das informações", "Organização visual");
        comentario = Validacao.texto("Comentário", comentario, 5, 500, true);
        nome = Validacao.texto("Nome opcional", nome, 2, 100, false);
    }
    public AvaliacaoExperiencia comControle(Controle novo) { return new AvaliacaoExperiencia(novo, nota, aspecto, comentario, nome); }
}
