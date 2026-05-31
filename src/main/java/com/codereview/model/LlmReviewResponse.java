package com.codereview.model;

import com.codereview.model.ReviewComment.Category;
import com.codereview.model.ReviewComment.Severity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LlmReviewResponse {

    private List<LlmComment> comments;
    private String           summary;
    private Stats            stats;

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class LlmComment {
        private String   filePath;
        private Integer  lineNumber;
        private Severity severity;
        private Category category;
        private String   title;
        private String   explanation;
        private String   suggestion;
    }

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Stats {
        private int critical;
        private int high;
        private int medium;
        private int low;
        private int info;
    }
}