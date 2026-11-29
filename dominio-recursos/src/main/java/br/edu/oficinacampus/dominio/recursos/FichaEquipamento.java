package br.edu.oficinacampus.dominio.recursos;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.Objects;

/** Raiz do agregado equipamento; valida seus próprios valores sem consultar outros cadastros. */
public record FichaEquipamento(Controle controle, String nome, String tipo, String instrucoes) implements Cadastro<FichaEquipamento> {
    public FichaEquipamento {
        Objects.requireNonNull(controle);
        nome = Validacao.texto("Nome", nome, 2, 80, true);
        tipo = Validacao.opcao("Tipo", tipo, "Audiovisual", "Informática", "Ferramenta", "Outro");
        instrucoes = Validacao.texto("Instruções de uso", instrucoes, 0, 500, false);
    }
    public FichaEquipamento comControle(Controle novo) { return new FichaEquipamento(novo, nome, tipo, instrucoes); }
}
