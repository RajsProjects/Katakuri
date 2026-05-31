package com.codereview.repository;

import com.codereview.model.RepoConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RepoConfigRepository
        extends JpaRepository<RepoConfig, String> {}