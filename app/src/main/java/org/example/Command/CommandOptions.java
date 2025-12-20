package org.example.Command;

import picocli.CommandLine;

@CommandLine.Command(
        name = "flow-pulse",
        mixinStandardHelpOptions = true,
        version = "app 1.0",
        description = "CLI tool for monitoring GitHub workflow runs."
)
public class CommandOptions implements Runnable {

    @CommandLine.Option(
            names = "--repo",
            required = true,
            description = "GitHub repository in the form owner/repo"
    )
    private String repo;

    @CommandLine.Option(
            names = "--token",
            required = true,
            description = "GitHub personal access token"
    )
    private String token;

    @Override public void run() {
        System.out.println("repo: " + repo);
        System.out.println("token: " + token);
    }
}
