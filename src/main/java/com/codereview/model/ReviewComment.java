package com.codereview.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.Instant;

@Entity
@Table(name = "review_comments",
        indexes = {
                @Index(name = "idx_comment_review_id", columnList = "review_id"),
                @Index(name = "idx_comment_severity",  columnList = "severity"),
                @Index(name = "idx_comment_category",  columnList = "category")
        })
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class ReviewComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "review_id", nullable = false)
    private PullRequestReview review;

    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;

    @Column(name = "line_number")
    private Integer lineNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 20)
    private Severity severity;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private Category category;

    @Column(name = "title", length = 200)
    private String title;

    @Column(name = "explanation", columnDefinition = "TEXT")
    private String explanation;

    @Column(name = "suggestion", columnDefinition = "TEXT")
    private String suggestion;

    @Column(name = "github_comment_id")
    private Long githubCommentId;

    @Column(name = "dismissed")
    @Builder.Default
    private Boolean dismissed = false;

    @Column(name = "false_positive")
    @Builder.Default
    private Boolean falsePositive = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    public enum Severity {
        CRITICAL, HIGH, MEDIUM, LOW, INFO;

        public boolean isBlocker() {
            return this == CRITICAL || this == HIGH;
        }
    }

    public enum Category {
        BUG, SECURITY, PERFORMANCE, CODE_SMELL, STYLE, DOCUMENTATION
    }
}