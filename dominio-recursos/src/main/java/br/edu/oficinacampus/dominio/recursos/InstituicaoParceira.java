package br.edu.oficinacampus.dominio.recursos;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.Objects;

/** Raiz do agregado instituição parceira; valida seus próprios valores sem consultar outros cadastros. */
public record InstituicaoParceira(Controle controle, String nome, String modalidade, String contato) implements Cadastro<InstituicaoParceira> {
    public InstituicaoParceira {
        Objects.requireNonNull(controle);
        nome = Validacao.texto("Nome", nome, 2, 120, true);
        modalidade = Validacao.opcao("Modalidade de apoio", modalidade, "Divulgação", "Cultural", "Institucional");
        contato = Validacao.texto("Informações de contato", contato, 0, 300, false);
    }
    public InstituicaoParceira comControle(Controle novo) { return new InstituicaoParceira(novo, nome, modalidade, contato); }
}
