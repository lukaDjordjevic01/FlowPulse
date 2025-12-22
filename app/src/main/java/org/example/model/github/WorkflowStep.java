package org.example.model.github;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WorkflowStep {

    private String name;
    private Integer number;
    private String status;
    private String conclusion;

    @JsonProperty("started_at")
    private Instant startedAt;

    @JsonProperty("completed_at")
    private Instant completedAt;

    public String getName() { return name; }
    public Integer getNumber() { return number; }
    public String getStatus() { return status; }
    public String getConclusion() { return conclusion; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getCompletedAt() { return completedAt; }

    @Override
    public String toString() {
        return String.format(
                "Step: %s  %s/%s  step=%02d  %s",
                startedAt != null ? startedAt : "-",
                status,
                conclusion != null ? conclusion : "-",
                number,
                name
        );
    }

}
