package com.codereview.kafka;

import com.codereview.model.PrReviewEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PrEventProducer {

    private final KafkaTemplate<String, PrReviewEvent> kafkaTemplate;

    @Value("${app.kafka.topic.pr-events}")
    private String prEventsTopic;

    public void publishPrEvent(PrReviewEvent event) {
        String key = event.getRepoFullName() + ":" + event.getPrNumber();

        kafkaTemplate.send(prEventsTopic, key, event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish: repo={} pr={}",
                                event.getRepoFullName(),
                                event.getPrNumber(), ex);
                    } else {
                        log.debug("Published: partition={} offset={}",
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}