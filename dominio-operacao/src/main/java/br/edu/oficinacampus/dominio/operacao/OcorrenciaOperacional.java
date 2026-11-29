package br.edu.oficinacampus.dominio.operacao;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.Objects;

/** Raiz do agregado ocorrência; valida seus próprios valores sem consultar outros cadastros. */
public record OcorrenciaOperacional(Controle controle, String titulo, String descricao, String local, String situacao) implements Cadastro<OcorrenciaOperacional> {
    public OcorrenciaOperacional {
        Objects.requireNonNull(controle);
        titulo = Validacao.texto("Título", titulo, 3, 100, true);
        descricao = Validacao.texto("Descrição", descricao, 1, 1000, true);
        local = Validacao.texto("Local declarado", local, 0, 150, false);
        situacao = Validacao.opcao("Situação", situacao, "Aberta", "Em atendimento", "Resolvida");
    }
    public OcorrenciaOperacional comControle(Controle novo) { return new OcorrenciaOperacional(novo, titulo, descricao, local, situacao); }
}
