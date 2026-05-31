package com.codereview.webhook;

import com.codereview.kafka.PrEventProducer;
import com.codereview.model.GitHubDtos.PullRequestEvent;
import com.codereview.model.PrReviewEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/webhooks/github")
@RequiredArgsConstructor
@Slf4j
public class GitHubWebhookController {

    private final WebhookSignatureValidator signatureValidator;
    private final PrEventProducer           prEventProducer;
    private final ObjectMapper              objectMapper;

    @PostMapping
    public ResponseEntity<String> handleWebhook(
            @RequestHeader(value = "X-Hub-Signature-256",
                    required = false) String signature,
            @RequestHeader(value = "X-GitHub-Event",
                    required = false) String eventType,
            @RequestHeader(value = "X-GitHub-Delivery",
                    required = false) String deliveryId,
            @RequestBody byte[] rawPayload) {

        // Guard 1 — payload size check
        if (rawPayload == null || rawPayload.length > 25 * 1024 * 1024) {
            log.warn("Rejected invalid payload size delivery={}", deliveryId);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid payload");
        }

        // Guard 2 — HMAC signature validation
        if (!signatureValidator.isValid(rawPayload, signature)) {
            log.warn("Invalid signature delivery={}", deliveryId);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid signature");
        }

        // Guard 3 — only process pull_request events
        if (!"pull_request".equals(eventType)) {
            return ResponseEntity.ok("Ignored: " + eventType);
        }

        try {
            PullRequestEvent event = objectMapper.readValue(
                    rawPayload, PullRequestEvent.class);

            // Guard 4 — only reviewable actions
            if (!event.isReviewable()) {
                return ResponseEntity.ok(
                        "Ignored action: " + event.getAction());
            }

            // Guard 5 — null safety
            if (event.getPullRequest() == null
                    || event.getRepository() == null
                    || event.getPullRequest().getUser() == null
                    || event.getPullRequest().getHead() == null
                    || event.getPullRequest().getBase() == null) {
                log.warn("Incomplete payload delivery={}", deliveryId);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Incomplete payload");
            }

            var pr   = event.getPullRequest();
            var repo = event.getRepository();

            PrReviewEvent reviewEvent = PrReviewEvent.builder()
                    .eventId(deliveryId != null
                            ? deliveryId : UUID.randomUUID().toString())
                    .repoFullName(repo.getFullName())
                    .prNumber(pr.getNumber())
                    .prTitle(pr.getTitle())
                    .prAuthor(pr.getUser().getLogin())
                    .headSha(pr.getHead().getSha())
                    .baseSha(pr.getBase().getSha())
                    .receivedAt(Instant.now())
                    .retryCount(0)
                    .build();

            prEventProducer.publishPrEvent(reviewEvent);

            log.info("PR queued: repo={} pr={} sha={}",
                    repo.getFullName(),
                    pr.getNumber(),
                    pr.getHead().getSha());

            return ResponseEntity.ok("Review queued: " + deliveryId);

        } catch (Exception e) {
            log.error("Webhook processing failed delivery={}", deliveryId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Processing error");
        }
    }
}