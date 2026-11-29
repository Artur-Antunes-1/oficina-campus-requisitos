package br.edu.oficinacampus.apresentacao.relacionamento;

import br.edu.oficinacampus.dominio.relacionamento.SugestaoOficina;
import br.edu.oficinacampus.aplicacao.relacionamento.SugestaoOficinaServico;
import br.edu.oficinacampus.dominio.compartilhado.Controle;
import br.edu.oficinacampus.apresentacao.compartilhada.ControladorCadastro;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/registros/sugestoes")
public class SugestaoOficinaControlador extends ControladorCadastro<SugestaoOficina, SugestaoOficinaFormulario> {
    public SugestaoOficinaControlador(SugestaoOficinaServico servico) { super("sugestoes", servico); }
    protected SugestaoOficina agregado(SugestaoOficinaFormulario dados, Controle controle) {
        return new SugestaoOficina(controle, dados.titulo(), dados.descricao(), dados.justificativa(), dados.publico());
    }
    protected SugestaoOficinaFormulario formulario(SugestaoOficina agregado) { return new SugestaoOficinaFormulario(agregado.titulo(), agregado.descricao(), agregado.justificativa(), agregado.publico()); }
}
