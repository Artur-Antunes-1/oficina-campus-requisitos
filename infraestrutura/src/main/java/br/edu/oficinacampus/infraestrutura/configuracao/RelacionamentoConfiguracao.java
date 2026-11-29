package br.edu.oficinacampus.infraestrutura.configuracao;

import br.edu.oficinacampus.dominio.relacionamento.*;
import br.edu.oficinacampus.aplicacao.relacionamento.*;
import br.edu.oficinacampus.aplicacao.compartilhada.Eventos;
import org.springframework.context.annotation.*;

@Configuration
public class RelacionamentoConfiguracao {
    @Bean public FichaParticipanteServico participantesServico(FichaParticipanteRepositorio repositorio, Eventos eventos) { return new FichaParticipanteServico(repositorio, eventos); }
    @Bean public SugestaoOficinaServico sugestoesServico(SugestaoOficinaRepositorio repositorio, Eventos eventos) { return new SugestaoOficinaServico(repositorio, eventos); }
    @Bean public SolicitacaoAtendimentoServico atendimentosServico(SolicitacaoAtendimentoRepositorio repositorio, Eventos eventos) { return new SolicitacaoAtendimentoServico(repositorio, eventos); }
    @Bean public AvaliacaoExperienciaServico avaliacoesServico(AvaliacaoExperienciaRepositorio repositorio, Eventos eventos) { return new AvaliacaoExperienciaServico(repositorio, eventos); }
}
