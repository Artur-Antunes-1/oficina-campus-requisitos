package br.edu.oficinacampus.infraestrutura.configuracao;

import br.edu.oficinacampus.dominio.operacao.*;
import br.edu.oficinacampus.aplicacao.operacao.*;
import br.edu.oficinacampus.aplicacao.compartilhada.Eventos;
import org.springframework.context.annotation.*;

@Configuration
public class OperacaoConfiguracao {
    @Bean public TarefaOrganizacaoServico tarefasServico(TarefaOrganizacaoRepositorio repositorio, Eventos eventos) { return new TarefaOrganizacaoServico(repositorio, eventos); }
    @Bean public ProcedimentoOperacionalServico procedimentosServico(ProcedimentoOperacionalRepositorio repositorio, Eventos eventos) { return new ProcedimentoOperacionalServico(repositorio, eventos); }
    @Bean public TrilhaEstudoServico trilhasServico(TrilhaEstudoRepositorio repositorio, Eventos eventos) { return new TrilhaEstudoServico(repositorio, eventos); }
    @Bean public OcorrenciaOperacionalServico ocorrenciasServico(OcorrenciaOperacionalRepositorio repositorio, Eventos eventos) { return new OcorrenciaOperacionalServico(repositorio, eventos); }
}
