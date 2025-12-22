package org.example.model.github;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WorkflowJobsResponse {

    @JsonProperty("total_count")
    private Integer totalCount;

    private List<WorkflowJob> jobs;

    public Integer getTotalCount() {
        return totalCount;
    }

    public List<WorkflowJob> getJobs() {
        return jobs;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Total jobs: ").append(totalCount).append("\n");

        if (jobs != null) {
            for (WorkflowJob job : jobs) {
                sb.append(job).append("\n");
            }
        }

        return sb.toString();
    }
}
