package com.codereview.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "repo_configs")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class RepoConfig {

    @Id
    @Column(name = "repo_full_name", nullable = false, length = 255)
    private String repoFullName;

    @ElementCollection
    @CollectionTable(
            name = "repo_config_categories",
            joinColumns = @JoinColumn(name = "repo_full_name"))
    @Column(name = "category")
    private List<String> enabledCategories;

    @ElementCollection
    @CollectionTable(
            name = "repo_config_block_severities",
            joinColumns = @JoinColumn(name = "repo_full_name"))
    @Column(name = "severity")
    private List<String> blockOnSeverities;

    @Column(name = "post_status_check")
    @Builder.Default
    private boolean postStatusCheck = false;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}