package br.edu.oficinacampus.dominio.relacionamento;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.Objects;

/** Raiz do agregado participante; valida seus próprios valores sem consultar outros cadastros. */
public record FichaParticipante(Controle controle, String nome, String contato, String area, String observacoes) implements Cadastro<FichaParticipante> {
    public FichaParticipante {
        Objects.requireNonNull(controle);
        nome = Validacao.texto("Nome", nome, 2, 100, true);
        contato = Validacao.texto("Contato declarado", contato, 5, 120, true);
        area = Validacao.opcao("Área de interesse", area, "Programação", "Dados", "Design", "Outros");
        observacoes = Validacao.texto("Observações", observacoes, 0, 500, false);
    }
    public FichaParticipante comControle(Controle novo) { return new FichaParticipante(novo, nome, contato, area, observacoes); }
}
