package br.edu.oficinacampus.infraestrutura.catalogopublico;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;

@Component
@Profile("distribuido & worker")
class ConsumidorOficinas {
    private static final Logger LOG = LoggerFactory.getLogger(ConsumidorOficinas.class);
    private final ObjectMapper json;
    private final ProjecaoOficinas projecao;

    ConsumidorOficinas(ObjectMapper json, ProjecaoOficinas projecao) {
        this.json = json;
        this.projecao = projecao;
    }

    @RabbitListener(queues = FilasOficinas.FILA)
    void receber(Message mensagem) {
        EventoOficina evento;
        try {
            evento = json.readValue(mensagem.getBody(), EventoOficina.class);
        } catch (IOException e) {
            throw new AmqpRejectAndDontRequeueException("Evento de oficina inválido.", e);
        }
        if (evento == null) throw new AmqpRejectAndDontRequeueException("Evento de oficina vazio.");

        try {
            if (projecao.aplicar(evento)) {
                LOG.info("Catálogo atualizado para a oficina {} na versão {}. Visível: {}",
                    evento.id(), evento.versao(), evento.publicada() != null);
            } else {
                LOG.info("Versão {} da oficina {} já aplicada ou superada.", evento.versao(), evento.id());
            }
        } catch (DataAccessException e) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException interrompido) {
                Thread.currentThread().interrupt();
            }
            throw e;
        }
    }
}
