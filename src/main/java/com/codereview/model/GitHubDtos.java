package com.codereview.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.util.List;

public final class GitHubDtos {

    private GitHubDtos() {}

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PullRequestEvent {
        private String action;

        @JsonProperty("pull_request")
        private PullRequest pullRequest;

        private Repository repository;

        public boolean isReviewable() {
            return "opened".equals(action)
                    || "synchronize".equals(action)
                    || "reopened".equals(action);
        }
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PullRequest {
        private Long   number;
        private String title;
        private String state;

        @JsonProperty("html_url")
        private String htmlUrl;

        private User user;
        private Head head;
        private Base base;

        @JsonProperty("changed_files")
        private Integer changedFiles;

        private Integer additions;
        private Integer deletions;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Head {
        private String sha;
        private String ref;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Base {
        private String sha;
        private String ref;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class User {
        private Long   id;
        private String login;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Repository {
        @JsonProperty("full_name")
        private String fullName;

        private String name;

        @JsonProperty("private")
        private Boolean isPrivate;

        @JsonProperty("default_branch")
        private String defaultBranch;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PrFile {
        @JsonProperty("filename")
        private String filename;

        private String  status;
        private Integer additions;
        private Integer deletions;
        private Integer changes;

        @JsonProperty("patch")
        private String patch;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateReviewRequest {
        @JsonProperty("commit_id")
        private String commitId;

        private String body;
        private String event;
        private List<CreateReviewCommentRequest> comments;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateReviewCommentRequest {
        private String  path;
        private String  body;
        private String  side;
        private Integer line;
    }
}