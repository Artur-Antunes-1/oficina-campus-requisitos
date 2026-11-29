package br.edu.oficinacampus.apresentacao.conteudo;

import br.edu.oficinacampus.aplicacao.conteudo.*;
import br.edu.oficinacampus.dominio.compartilhado.Estado;
import br.edu.oficinacampus.apresentacao.compartilhada.ControladorCadastro.Saida;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
public class PortalControlador {
    private final MaterialApoioServico materiais;
    private final GuiaPreparacaoServico guias;
    private final PerguntaFrequenteServico faq;
    private final ComunicadoServico comunicados;
    public PortalControlador(MaterialApoioServico materiais, GuiaPreparacaoServico guias, PerguntaFrequenteServico faq, ComunicadoServico comunicados) {
        this.materiais = materiais;
        this.guias = guias;
        this.faq = faq;
        this.comunicados = comunicados;
    }
    @GetMapping("/api/public/conteudo") public List<Object> consultar() {
        List<Object> visiveis = new ArrayList<>();
        materiais.listar().stream().filter(a -> a.controle().estado() == Estado.VISIVEL).forEach(a -> { var c = a.controle(); visiveis.add(new Saida<>(c.id(), "materiais", new MaterialApoioFormulario(a.titulo(), a.endereco(), a.descricao()), c.estado().name(), c.versao(), c.criadoEm(), c.atualizadoEm())); });
        guias.listar().stream().filter(a -> a.controle().estado() == Estado.VISIVEL).forEach(a -> { var c = a.controle(); visiveis.add(new Saida<>(c.id(), "guias", new GuiaPreparacaoFormulario(a.titulo(), a.resumo(), a.instrucoes()), c.estado().name(), c.versao(), c.criadoEm(), c.atualizadoEm())); });
        faq.listar().stream().filter(a -> a.controle().estado() == Estado.VISIVEL).forEach(a -> { var c = a.controle(); visiveis.add(new Saida<>(c.id(), "faq", new PerguntaFrequenteFormulario(a.pergunta(), a.resposta(), a.assunto()), c.estado().name(), c.versao(), c.criadoEm(), c.atualizadoEm())); });
        comunicados.listar().stream().filter(a -> a.controle().estado() == Estado.VISIVEL).forEach(a -> { var c = a.controle(); visiveis.add(new Saida<>(c.id(), "comunicados", new ComunicadoFormulario(a.titulo(), a.mensagem(), a.etiqueta()), c.estado().name(), c.versao(), c.criadoEm(), c.atualizadoEm())); });
        return List.copyOf(visiveis);
    }
}
