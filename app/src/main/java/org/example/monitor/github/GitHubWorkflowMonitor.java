package org.example.monitor.github;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.client.github.GitHubActionsClient;
import org.example.client.github.GitHubApiConfig;
import org.example.model.github.WorkflowJobsResponse;
import org.example.model.github.WorkflowRunsResponse;
import org.example.monitor.FlowMonitor;

public class GitHubWorkflowMonitor implements FlowMonitor {

    private final GitHubApiConfig config;
    private final GitHubActionsClient client;
    private final String repo;

    public GitHubWorkflowMonitor(String token, String repo) {
        config = new GitHubApiConfig(token);
        client = new GitHubActionsClient(config);
        this.repo = repo;
    }

    @Override
    public void start() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());

            WorkflowRunsResponse workflowRunsResponse = mapper.readValue(client.getWorkflowRuns(repo),
                    WorkflowRunsResponse.class);

            for (var run : workflowRunsResponse.getWorkflowRuns()) {
                System.out.println(run);
                WorkflowJobsResponse workflowJobsResponse = mapper.readValue(client.getJobsForRun(repo, run.getId()),
                        WorkflowJobsResponse.class);
                for (var job : workflowJobsResponse.getJobs()) {
                    System.out.println("--> " + job);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
