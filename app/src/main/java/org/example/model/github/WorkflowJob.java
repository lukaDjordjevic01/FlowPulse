package org.example.model.github;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WorkflowJob {

    private long id;
    private String name;
    private String status;
    private String conclusion;

    @JsonProperty("started_at")
    private Instant startedAt;

    @JsonProperty("completed_at")
    private Instant completedAt;

    @JsonProperty("run_id")
    private long runId;

    @JsonProperty("html_url")
    private String htmlUrl;

    private List<WorkflowStep> steps;

    public long getId() { return id; }
    public String getName() { return name; }
    public String getStatus() { return status; }
    public String getConclusion() { return conclusion; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getCompletedAt() { return completedAt; }
    public long getRunId() { return runId; }
    public String getHtmlUrl() { return htmlUrl; }
    public List<WorkflowStep> getSteps() { return steps; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append(String.format(
                "Job: %s  %s/%s  %-20s  jobId=%d  runId=%d%n",
                startedAt != null ? startedAt : "-",
                status,
                conclusion != null ? conclusion : "-",
                name,
                id,
                runId
        ));

        if (steps != null) {
            for (WorkflowStep step : steps) {
                sb.append("---->").append(step).append("\n");
            }
        }

        return sb.toString();
    }

}
