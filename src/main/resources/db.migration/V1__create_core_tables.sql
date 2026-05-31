CREATE TABLE IF NOT EXISTS pull_request_reviews (
                                                    id                    BIGSERIAL PRIMARY KEY,
                                                    repo_full_name        VARCHAR(255)    NOT NULL,
                                                    pr_number             BIGINT          NOT NULL,
                                                    pr_title              VARCHAR(500),
                                                    pr_author             VARCHAR(100),
                                                    head_sha              VARCHAR(40),
                                                    base_sha              VARCHAR(40),
                                                    status                VARCHAR(20)     NOT NULL DEFAULT 'PENDING',
                                                    llm_provider          VARCHAR(30),
                                                    analysis_duration_ms  BIGINT,
                                                    total_files_reviewed  INTEGER,
                                                    created_at            TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
                                                    updated_at            TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
                                                    CONSTRAINT uq_pr_review UNIQUE (repo_full_name, pr_number, head_sha)
);

CREATE INDEX idx_pr_repo_number ON pull_request_reviews (repo_full_name, pr_number);
CREATE INDEX idx_pr_commit_sha  ON pull_request_reviews (head_sha);
CREATE INDEX idx_pr_status      ON pull_request_reviews (status);

CREATE TABLE IF NOT EXISTS review_comments (
                                               id                  BIGSERIAL PRIMARY KEY,
                                               review_id           BIGINT       NOT NULL
                                                   REFERENCES pull_request_reviews(id)
                                                       ON DELETE CASCADE,
                                               file_path           VARCHAR(500) NOT NULL,
                                               line_number         INTEGER,
                                               severity            VARCHAR(20)  NOT NULL,
                                               category            VARCHAR(30)  NOT NULL,
                                               title               VARCHAR(200),
                                               explanation         TEXT,
                                               suggestion          TEXT,
                                               github_comment_id   BIGINT,
                                               dismissed           BOOLEAN      NOT NULL DEFAULT FALSE,
                                               false_positive      BOOLEAN      NOT NULL DEFAULT FALSE,
                                               created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_comment_review_id ON review_comments (review_id);
CREATE INDEX idx_comment_severity  ON review_comments (severity);
CREATE INDEX idx_comment_category  ON review_comments (category);