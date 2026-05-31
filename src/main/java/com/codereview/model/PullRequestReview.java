package com.codereview.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pull_request_reviews",
        indexes = {
                @Index(name = "idx_pr_repo_number", columnList = "repo_full_name, pr_number"),
                @Index(name = "idx_pr_commit_sha",  columnList = "head_sha"),
                @Index(name = "idx_pr_status",      columnList = "status")
        })
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class PullRequestReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "repo_full_name", nullable = false, length = 255)
    private String repoFullName;

    @Column(name = "pr_number", nullable = false)
    private Long prNumber;

    @Column(name = "pr_title", length = 500)
    private String prTitle;

    @Column(name = "pr_author", length = 100)
    private String prAuthor;

    @Column(name = "head_sha", length = 40)
    private String headSha;

    @Column(name = "base_sha", length = 40)
    private String baseSha;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ReviewStatus status;

    @Column(name = "llm_provider", length = 30)
    private String llmProvider;

    @Column(name = "analysis_duration_ms")
    private Long analysisDurationMs;

    @Column(name = "total_files_reviewed")
    private Integer totalFilesReviewed;

    @OneToMany(mappedBy = "review",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    @Builder.Default
    private List<ReviewComment> comments = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    public enum ReviewStatus {
        PENDING, IN_PROGRESS, COMPLETED, FAILED, SKIPPED
    }

    public long criticalCount() {
        return comments.stream()
                .filter(c -> c.getSeverity() == ReviewComment.Severity.CRITICAL)
                .count();
    }

    public long highCount() {
        return comments.stream()
                .filter(c -> c.getSeverity() == ReviewComment.Severity.HIGH)
                .count();
    }
}