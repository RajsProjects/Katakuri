package com.codereview.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

@ConfigurationProperties(prefix = "app")
@Data
@Validated
public class AppProperties {    

    @NotNull
    private GithubProperties github = new GithubProperties();

    @NotNull
    private ReviewProperties review = new ReviewProperties();

    @NotNull
    private KafkaTopicProperties kafka = new KafkaTopicProperties();

    @Data
    public static class GithubProperties {
        @NotBlank
        private String webhookSecret;

        @NotBlank
        private String token;

        private String apiBaseUrl = "https://api.github.com";
    }

    @Data
    public static class ReviewProperties {
        @Positive
        private int maxFilesPerPr = 50;

        @Positive
        private int chunkSize = 3000;

        private List<String> supportedExtensions = List.of(
                ".java", ".kt", ".py", ".js", ".ts", ".go"
        );

        private List<String> skipPaths = List.of(
                "*/test/*", "*/generated/*", "*.min.js", "*.lock"
        );
    }

    @Data
    public static class KafkaTopicProperties {
        private TopicNames topic           = new TopicNames();
        private int        partitions      = 1;
        private int        replicationFactor = 1;

        @Data
        public static class TopicNames {
            private String prEvents      = "pr-events";
            private String reviewResults = "review-results";
        }
    }
}