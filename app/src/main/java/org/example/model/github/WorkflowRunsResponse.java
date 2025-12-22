package org.example.model.github;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WorkflowRunsResponse {
    @JsonProperty("total_count")
    private Integer totalCount;

    @JsonProperty("workflow_runs")
    private List<WorkflowRun> workflowRuns;

    public Integer getTotalCount() {
        return totalCount;
    }

    public List<WorkflowRun> getWorkflowRuns() {
        return workflowRuns;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Total workflow runs: ").append(totalCount).append("\n");

        if (workflowRuns != null) {
            for (WorkflowRun run : workflowRuns) {
                sb.append(run).append("\n");
            }
        }

        return sb.toString();
    }

}
