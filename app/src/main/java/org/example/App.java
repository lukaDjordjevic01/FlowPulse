package org.example;

import org.example.Command.CommandOptions;
import picocli.CommandLine;

public class App {

    public static void main(String[] args) {
        int exitCode = new CommandLine(new CommandOptions()).execute(args);
        System.exit(exitCode);
    }

}
