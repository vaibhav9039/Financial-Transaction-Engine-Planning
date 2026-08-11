package com.financial.engine.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    public static final String SAGA_COMMANDS_TOPIC = "saga-commands";
    public static final String SAGA_EVENTS_TOPIC = "saga-events";

    @Bean
    public NewTopic sagaCommandsTopic() {
        return TopicBuilder.name(SAGA_COMMANDS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic sagaEventsTopic() {
        return TopicBuilder.name(SAGA_EVENTS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
