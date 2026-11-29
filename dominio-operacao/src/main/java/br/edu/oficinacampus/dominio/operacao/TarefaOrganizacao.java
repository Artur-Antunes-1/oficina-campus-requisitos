package br.edu.oficinacampus.dominio.operacao;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.Objects;

/** Raiz do agregado tarefa; valida seus próprios valores sem consultar outros cadastros. */
public record TarefaOrganizacao(Controle controle, String titulo, String instrucoes, String responsavel, String situacao) implements Cadastro<TarefaOrganizacao> {
    public TarefaOrganizacao {
        Objects.requireNonNull(controle);
        titulo = Validacao.texto("Título", titulo, 3, 100, true);
        instrucoes = Validacao.texto("Instruções", instrucoes, 0, 1000, false);
        responsavel = Validacao.texto("Responsável declarado", responsavel, 0, 100, false);
        situacao = Validacao.opcao("Situação", situacao, "Pendente", "Em andamento", "Concluída");
    }
    public TarefaOrganizacao comControle(Controle novo) { return new TarefaOrganizacao(novo, titulo, instrucoes, responsavel, situacao); }
}
