package org.example.client.github;

import java.time.Duration;
import java.util.Objects;

public class GitHubApiConfig {

    private final String token;
    private final String baseUrl;
    private final String userAgent;
    private final Duration timeout;

    public GitHubApiConfig(String token) {
        this(token, "https://api.github.com", "flowcatcher", Duration.ofSeconds(30));
    }

    public GitHubApiConfig(String token, String baseUrl, String userAgent, Duration timeout) {
        this.token = Objects.requireNonNull(token, "token must not be null");
        this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl must not be null");
        this.userAgent = Objects.requireNonNull(userAgent, "userAgent must not be null");
        this.timeout = Objects.requireNonNull(timeout, "timeout must not be null");
    }

    public String token() {
        return token;
    }

    public String baseUrl() {
        return baseUrl;
    }

    public String userAgent() {
        return userAgent;
    }

    public Duration timeout() {
        return timeout;
    }

}
