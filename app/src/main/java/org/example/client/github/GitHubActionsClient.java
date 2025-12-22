package org.example.client.github;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.Objects;

public class GitHubActionsClient {
    private final GitHubApiConfig config;
    private final HttpClient httpClient;

    public GitHubActionsClient(GitHubApiConfig config) {
        this.config = Objects.requireNonNull(config, "config must not be null");
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(config.timeout())
                .build();
    }

    public String getWorkflowRuns(String repo) throws IOException, InterruptedException {
        var ownerRepo = splitRepo(repo);

        var uri = URI.create(config.baseUrl()
                + "/repos/" + ownerRepo.get("owner")
                + "/" + ownerRepo.get("repo")
                + "/actions/runs?per_page=20");

        return sendRequest(uri);
    }

    public String getJobsForRun(String repo, long runId) throws IOException, InterruptedException {
        var ownerRepo = splitRepo(repo);

        var uri = URI.create(config.baseUrl()
                + "/repos/" + ownerRepo.get("owner")
                + "/" + ownerRepo.get("repo")
                + "/actions/runs/" + runId + "/jobs");

        return sendRequest(uri);
    }


    private HttpRequest.Builder baseRequest(URI uri) {
        return HttpRequest.newBuilder(uri)
                .timeout(config.timeout())
                .header("Accept", "application/vnd.github+json")
                .header("Authorization", "Bearer " + config.token())
                .header("X-GitHub-Api-Version", "2022-11-28")
                .header("User-Agent", config.userAgent());
    }

    private static Map<String, String> splitRepo(String repo) {
        Objects.requireNonNull(repo, "ownerRepo must not be null");

        String path = repo.replaceFirst("^(https?://)?(www\\.)?github\\.com/", "");
        String[] parts = path.split("/");

        if (parts.length < 2) {
            throw new IllegalArgumentException("Invalid repository format. Expected 'owner/repo' or GitHub URL.");
        }

        return Map.of(
                "owner", parts[0],
                "repo", parts[1]
        );
    }

    private static String truncate(String s, int maxLen) {
        if (s == null) return "";
        return s.length() <= maxLen ? s : s.substring(0, maxLen) + "...";
    }

    private String sendRequest (URI uri) throws IOException, InterruptedException {
        HttpRequest request = baseRequest(uri).GET().build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() / 100 != 2) {
            throw new IOException("GitHub API request failed: HTTP " + response.statusCode()
                    + " body=" + truncate(response.body(), 300));
        }

        return response.body();
    }
}
