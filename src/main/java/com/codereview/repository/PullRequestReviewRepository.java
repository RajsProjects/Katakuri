package com.codereview.repository;

import com.codereview.model.PullRequestReview;
import com.codereview.model.PullRequestReview.ReviewStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PullRequestReviewRepository
        extends JpaRepository<PullRequestReview, Long> {

    Optional<PullRequestReview> findByRepoFullNameAndPrNumber(
            String repoFullName, Long prNumber);

    Optional<PullRequestReview> findByRepoFullNameAndHeadSha(
            String repoFullName, String headSha);

    boolean existsByRepoFullNameAndHeadSha(
            String repoFullName, String headSha);

    @Modifying
    @Query("UPDATE PullRequestReview r SET r.status = :status WHERE r.id = :id")
    void updateStatus(
            @Param("id") Long id,
            @Param("status") ReviewStatus status);
}