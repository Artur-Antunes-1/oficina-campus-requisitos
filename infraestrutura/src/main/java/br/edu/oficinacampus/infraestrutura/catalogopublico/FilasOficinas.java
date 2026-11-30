package br.edu.oficinacampus.infraestrutura.catalogopublico;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration(proxyBeanMethods = false)
@Profile("distribuido")
class FilasOficinas {
    static final String FILA = "catalogo.oficinas.v1";
    static final String REJEITADAS = "catalogo.oficinas.v1.rejeitadas";

    @Bean
    Queue filaDeOficinas() {
        return QueueBuilder.durable(FILA).deadLetterExchange("").deadLetterRoutingKey(REJEITADAS).build();
    }

    @Bean
    Queue filaDeOficinasRejeitadas() {
        return QueueBuilder.durable(REJEITADAS).build();
    }

    @Configuration(proxyBeanMethods = false)
    @EnableScheduling
    @Profile("distribuido & !worker")
    static class AgendamentoDaOutbox {}
}
