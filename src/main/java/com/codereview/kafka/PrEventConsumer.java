package com.codereview.kafka;

import com.codereview.model.PrReviewEvent;
import com.codereview.service.ReviewOrchestrationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PrEventConsumer {

    private final ReviewOrchestrationService orchestrationService;

    @KafkaListener(
            topics      = "${app.kafka.topic.pr-events}",
            groupId     = "${spring.kafka.consumer.group-id}",
            concurrency = "3"
    )
    public void consume(
            ConsumerRecord<String, PrReviewEvent> record,
            Acknowledgment ack) {

        PrReviewEvent event = record.value();

        log.info("Consuming: repo={} pr={} sha={}",
                event.getRepoFullName(),
                event.getPrNumber(),
                event.getHeadSha());

        try {
            orchestrationService.processReview(event);
            ack.acknowledge();
            log.info("Review done: repo={} pr={}",
                    event.getRepoFullName(),
                    event.getPrNumber());
        } catch (Exception e) {
            log.error("Review failed: repo={} pr={}",
                    event.getRepoFullName(),
                    event.getPrNumber(), e);
            ack.acknowledge();
        }
    }
}