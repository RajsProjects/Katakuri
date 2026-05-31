package com.codereview.config;

import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@RequiredArgsConstructor
public class KafkaConfig {

    private final AppProperties appProperties;

    @Bean
    public NewTopic prEventsTopic() {
        var k = appProperties.getKafka();
        return TopicBuilder
                .name(k.getTopic().getPrEvents())
                .partitions(k.getPartitions())
                .replicas(k.getReplicationFactor())
                .build();
    }

    @Bean
    public NewTopic reviewResultsTopic() {
        var k = appProperties.getKafka();
        return TopicBuilder
                .name(k.getTopic().getReviewResults())
                .partitions(k.getPartitions())
                .replicas(k.getReplicationFactor())
                .build();
    }
}