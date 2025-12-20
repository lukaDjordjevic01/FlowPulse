package org.example.monitor.github;

import org.example.client.github.GitHubActionsClient;
import org.example.client.github.GitHubApiConfig;
import org.example.monitor.FlowMonitor;

public class WorkflowMonitor implements FlowMonitor {

    private final GitHubApiConfig config;
    private final GitHubActionsClient client;
    private final String repo;

    public WorkflowMonitor(String token, String repo) {
        config = new GitHubApiConfig(token);
        client = new GitHubActionsClient(config);
        this.repo = repo;
    }

    @Override
    public void start() {
        try {
            System.out.println(client.getWorkflowRuns(repo, 100));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
