package br.edu.oficinacampus.infraestrutura.catalogopublico;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Profile("distribuido & !worker")
class PublicadorOutboxOficinas {
    private static final Logger LOG = LoggerFactory.getLogger(PublicadorOutboxOficinas.class);
    private final OutboxOficinas outbox;
    private final RabbitTemplate rabbit;

    PublicadorOutboxOficinas(OutboxOficinas outbox, RabbitTemplate rabbit) {
        this.outbox = outbox;
        this.rabbit = rabbit;
    }

    @Scheduled(fixedDelayString = "${campus.catalogo.intervalo-ms:1000}")
    void publicarPendentes() {
        for (var evento : outbox.pendentes()) {
            try {
                var confirmacao = new CorrelationData();
                var mensagem = MessageBuilder.withBody(evento.payload().getBytes(StandardCharsets.UTF_8))
                    .setMessageId(Long.toString(evento.id()))
                    .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                    .setDeliveryMode(MessageDeliveryMode.PERSISTENT)
                    .build();
                rabbit.send("", FilasOficinas.FILA, mensagem, confirmacao);
                var resultado = confirmacao.getFuture().get(5, TimeUnit.SECONDS);
                if (!resultado.isAck() || confirmacao.getReturned() != null) {
                    LOG.warn("RabbitMQ não aceitou o evento {}. A outbox fará nova tentativa.", evento.id());
                    return;
                }
                outbox.confirmar(evento.id());
                LOG.info("RabbitMQ confirmou o evento de oficina {}", evento.id());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception e) {
                LOG.warn("Evento de oficina {} pendente na outbox: {}", evento.id(), e.getMessage());
                return;
            }
        }
    }
}
