package br.edu.oficinacampus.apresentacao.relacionamento;

import br.edu.oficinacampus.dominio.relacionamento.SolicitacaoAtendimento;
import br.edu.oficinacampus.aplicacao.relacionamento.SolicitacaoAtendimentoServico;
import br.edu.oficinacampus.dominio.compartilhado.Controle;
import br.edu.oficinacampus.apresentacao.compartilhada.ControladorCadastro;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/registros/atendimentos")
public class SolicitacaoAtendimentoControlador extends ControladorCadastro<SolicitacaoAtendimento, SolicitacaoAtendimentoFormulario> {
    public SolicitacaoAtendimentoControlador(SolicitacaoAtendimentoServico servico) { super("atendimentos", servico); }
    protected SolicitacaoAtendimento agregado(SolicitacaoAtendimentoFormulario dados, Controle controle) {
        return new SolicitacaoAtendimento(controle, dados.assunto(), dados.descricao(), dados.categoria(), dados.resposta());
    }
    protected SolicitacaoAtendimentoFormulario formulario(SolicitacaoAtendimento agregado) { return new SolicitacaoAtendimentoFormulario(agregado.assunto(), agregado.descricao(), agregado.categoria(), agregado.resposta()); }
}
