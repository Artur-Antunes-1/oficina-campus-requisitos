package br.edu.oficinacampus.infraestrutura.configuracao;

import br.edu.oficinacampus.dominio.conteudo.*;
import br.edu.oficinacampus.aplicacao.conteudo.*;
import br.edu.oficinacampus.aplicacao.compartilhada.Eventos;
import org.springframework.context.annotation.*;

@Configuration
public class ConteudoConfiguracao {
    @Bean public MaterialApoioServico materiaisServico(MaterialApoioRepositorio repositorio, Eventos eventos) { return new MaterialApoioServico(repositorio, eventos); }
    @Bean public GuiaPreparacaoServico guiasServico(GuiaPreparacaoRepositorio repositorio, Eventos eventos) { return new GuiaPreparacaoServico(repositorio, eventos); }
    @Bean public PerguntaFrequenteServico faqServico(PerguntaFrequenteRepositorio repositorio, Eventos eventos) { return new PerguntaFrequenteServico(repositorio, eventos); }
    @Bean public ComunicadoServico comunicadosServico(ComunicadoRepositorio repositorio, Eventos eventos) { return new ComunicadoServico(repositorio, eventos); }
}
