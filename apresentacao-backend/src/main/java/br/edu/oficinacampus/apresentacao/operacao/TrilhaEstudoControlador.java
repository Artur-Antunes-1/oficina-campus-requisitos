package br.edu.oficinacampus.apresentacao.operacao;

import br.edu.oficinacampus.dominio.operacao.TrilhaEstudo;
import br.edu.oficinacampus.aplicacao.operacao.TrilhaEstudoServico;
import br.edu.oficinacampus.dominio.compartilhado.Controle;
import br.edu.oficinacampus.apresentacao.compartilhada.ControladorCadastro;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/registros/trilhas")
public class TrilhaEstudoControlador extends ControladorCadastro<TrilhaEstudo, TrilhaEstudoFormulario> {
    public TrilhaEstudoControlador(TrilhaEstudoServico servico) { super("trilhas", servico); }
    protected TrilhaEstudo agregado(TrilhaEstudoFormulario dados, Controle controle) {
        return new TrilhaEstudo(controle, dados.titulo(), dados.objetivo(), dados.etapas(), dados.situacao());
    }
    protected TrilhaEstudoFormulario formulario(TrilhaEstudo agregado) { return new TrilhaEstudoFormulario(agregado.titulo(), agregado.objetivo(), agregado.etapas(), agregado.situacao()); }
}
