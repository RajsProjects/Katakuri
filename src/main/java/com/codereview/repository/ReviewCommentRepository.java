package com.codereview.repository;

import com.codereview.model.ReviewComment;
import com.codereview.model.ReviewComment.Severity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReviewCommentRepository
        extends JpaRepository<ReviewComment, Long> {

    List<ReviewComment> findByReviewId(Long reviewId);

    List<ReviewComment> findByReviewIdAndSeverity(
            Long reviewId, Severity severity);

    @Modifying
    @Query("UPDATE ReviewComment c SET c.dismissed = true WHERE c.id = :id")
    void dismissComment(@Param("id") Long id);

    @Modifying
    @Query("""
        UPDATE ReviewComment c
        SET c.falsePositive = true, c.dismissed = true
        WHERE c.id = :id
        """)
    void markFalsePositive(@Param("id") Long id);

    @Query("""
        SELECT c.category, COUNT(c)
        FROM ReviewComment c
        WHERE c.review.repoFullName = :repo
          AND c.falsePositive = false
        GROUP BY c.category
        ORDER BY COUNT(c) DESC
        """)
    List<Object[]> countByCategory(@Param("repo") String repoFullName);

    @Query("""
        SELECT c.severity, COUNT(c)
        FROM ReviewComment c
        WHERE c.review.repoFullName = :repo
          AND c.falsePositive = false
        GROUP BY c.severity
        """)
    List<Object[]> countBySeverity(@Param("repo") String repoFullName);
}