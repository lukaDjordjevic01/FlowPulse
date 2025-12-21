package org.example.model.github;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WorkflowRun {

    private long id;
    private String name;
    private String status;
    private String conclusion;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("updated_at")
    private Instant updatedAt;

    @JsonProperty("run_started_at")
    private Instant runStartedAt;

    @JsonProperty("head_branch")
    private String headBranch;

    @JsonProperty("head_sha")
    private String headSha;

    @JsonProperty("html_url")
    private String htmlUrl;

    public long getId() { return id; }
    public String getName() { return name; }
    public String getStatus() { return status; }
    public String getConclusion() { return conclusion; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getRunStartedAt() { return runStartedAt; }
    public String getHeadBranch() { return headBranch; }
    public String getHeadSha() { return headSha; }
    public String getHtmlUrl() { return htmlUrl; }

    @Override
    public String toString() {
        String shortSha = headSha != null && headSha.length() >= 7
                ? headSha.substring(0, 7)
                : headSha;

        return String.format(
                "Workflow: %s  %s/%s  %-20s  branch=%s  sha=%s  id=%d",
                createdAt,
                status,
                conclusion != null ? conclusion : "-",
                name,
                headBranch,
                shortSha,
                id
        );
    }


}
