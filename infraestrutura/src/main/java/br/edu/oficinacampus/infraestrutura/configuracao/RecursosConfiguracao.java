package br.edu.oficinacampus.infraestrutura.configuracao;

import br.edu.oficinacampus.dominio.recursos.*;
import br.edu.oficinacampus.aplicacao.recursos.*;
import br.edu.oficinacampus.aplicacao.compartilhada.Eventos;
import org.springframework.context.annotation.*;

@Configuration
public class RecursosConfiguracao {
    @Bean public FichaEquipamentoServico equipamentosServico(FichaEquipamentoRepositorio repositorio, Eventos eventos) { return new FichaEquipamentoServico(repositorio, eventos); }
    @Bean public KitMateriaisServico kitsServico(KitMateriaisRepositorio repositorio, Eventos eventos) { return new KitMateriaisServico(repositorio, eventos); }
    @Bean public RecursoAcessibilidadeServico acessibilidadeServico(RecursoAcessibilidadeRepositorio repositorio, Eventos eventos) { return new RecursoAcessibilidadeServico(repositorio, eventos); }
    @Bean public InstituicaoParceiraServico parceirasServico(InstituicaoParceiraRepositorio repositorio, Eventos eventos) { return new InstituicaoParceiraServico(repositorio, eventos); }
}
