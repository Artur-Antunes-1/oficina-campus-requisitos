package br.edu.oficinacampus.apresentacao.operacao;

import br.edu.oficinacampus.dominio.operacao.ProcedimentoOperacional;
import br.edu.oficinacampus.aplicacao.operacao.ProcedimentoOperacionalServico;
import br.edu.oficinacampus.dominio.compartilhado.Controle;
import br.edu.oficinacampus.apresentacao.compartilhada.ControladorCadastro;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/registros/procedimentos")
public class ProcedimentoOperacionalControlador extends ControladorCadastro<ProcedimentoOperacional, ProcedimentoOperacionalFormulario> {
    public ProcedimentoOperacionalControlador(ProcedimentoOperacionalServico servico) { super("procedimentos", servico); }
    protected ProcedimentoOperacional agregado(ProcedimentoOperacionalFormulario dados, Controle controle) {
        return new ProcedimentoOperacional(controle, dados.titulo(), dados.finalidade(), dados.passos(), dados.situacao());
    }
    protected ProcedimentoOperacionalFormulario formulario(ProcedimentoOperacional agregado) { return new ProcedimentoOperacionalFormulario(agregado.titulo(), agregado.finalidade(), agregado.passos(), agregado.situacao()); }
}
