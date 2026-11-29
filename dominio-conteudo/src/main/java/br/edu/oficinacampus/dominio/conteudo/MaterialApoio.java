package br.edu.oficinacampus.dominio.conteudo;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.Objects;

/** Raiz do agregado material de apoio; valida seus próprios valores sem consultar outros cadastros. */
public record MaterialApoio(Controle controle, String titulo, String endereco, String descricao) implements Cadastro<MaterialApoio> {
    public MaterialApoio {
        Objects.requireNonNull(controle);
        titulo = Validacao.texto("Título", titulo, 3, 100, true);
        endereco = Validacao.endereco("Endereço do material", endereco);
        descricao = Validacao.texto("Descrição", descricao, 0, 300, false);
    }
    public MaterialApoio comControle(Controle novo) { return new MaterialApoio(novo, titulo, endereco, descricao); }
}
