CREATE TABLE IF NOT EXISTS repo_configs (
                                            repo_full_name    VARCHAR(255) PRIMARY KEY,
                                            post_status_check BOOLEAN      NOT NULL DEFAULT FALSE,
                                            updated_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS repo_config_categories (
                                                      repo_full_name VARCHAR(255) NOT NULL
                                                          REFERENCES repo_configs(repo_full_name) ON DELETE CASCADE,
                                                      category       VARCHAR(50)  NOT NULL
);

CREATE TABLE IF NOT EXISTS repo_config_block_severities (
                                                            repo_full_name VARCHAR(255) NOT NULL
                                                                REFERENCES repo_configs(repo_full_name) ON DELETE CASCADE,
                                                            severity       VARCHAR(20)  NOT NULL
);