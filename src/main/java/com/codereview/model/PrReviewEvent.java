package com.codereview.model;

import lombok.*;
import java.time.Instant;

@Data
@Builder
public class PrReviewEvent {

    private String  eventId;
    private String  repoFullName;
    private Long    prNumber;
    private String  prTitle;
    private String  prAuthor;
    private String  headSha;
    private String  baseSha;
    private Instant receivedAt;
    private int     retryCount;

    public PrReviewEvent withIncrementedRetry() {
        return PrReviewEvent.builder()
                .eventId(eventId)
                .repoFullName(repoFullName)
                .prNumber(prNumber)
                .prTitle(prTitle)
                .prAuthor(prAuthor)
                .headSha(headSha)
                .baseSha(baseSha)
                .receivedAt(receivedAt)
                .retryCount(retryCount + 1)
                .build();
    }
}