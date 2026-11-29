package br.edu.oficinacampus.aplicacao.conteudo;

import br.edu.oficinacampus.dominio.conteudo.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.dominio.compartilhado.PoliticaCiclo;

public final class PerguntaFrequenteServico extends ServicoCadastro<PerguntaFrequente> {
    public PerguntaFrequenteServico(PerguntaFrequenteRepositorio repositorio, Eventos eventos) {
        super(repositorio, eventos, "faq", new PoliticaCiclo.Conteudo());
    }
    protected java.util.List<String> valoresPesquisa(PerguntaFrequente agregado) {
        return java.util.List.of(java.util.Objects.toString(agregado.pergunta(), ""), java.util.Objects.toString(agregado.resposta(), ""), java.util.Objects.toString(agregado.assunto(), ""));
    }
}
