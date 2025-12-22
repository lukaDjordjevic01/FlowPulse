package org.example.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class RepoStateManager {

    private static final String STATE_DIR = ".flowpulse";
    private static final String STATE_FILE = "state.json";

    private final Path stateFilePath;
    private final ObjectMapper mapper;

    public RepoStateManager() {
        String userHome = System.getProperty("user.home");
        this.stateFilePath = Path.of(userHome, STATE_DIR, STATE_FILE);
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public Instant getLastPollTime(String repo) {
        Map<String, Instant> states = loadAll();
        return states.get(normalizeRepo(repo));
    }

    public void saveLastPollTime(String repo, Instant time) {
        Map<String, Instant> states = loadAll();
        states.put(normalizeRepo(repo), time);
        writeAll(states);
    }

    private Map<String, Instant> loadAll() {
        if (!Files.exists(stateFilePath)) {
            return new HashMap<>();
        }

        try {
            String json = Files.readString(stateFilePath);
            return mapper.readValue(json, new TypeReference<Map<String, Instant>>() {});
        } catch (IOException e) {
            System.err.println("Warning: Could not load state file: " + e.getMessage());
            return new HashMap<>();
        }
    }

    private void writeAll(Map<String, Instant> states) {
        try {
            Files.createDirectories(stateFilePath.getParent());
            String json = mapper.writeValueAsString(states);
            Files.writeString(stateFilePath, json);
        } catch (IOException e) {
            System.err.println("Warning: Could not save state file: " + e.getMessage());
        }
    }

    private String normalizeRepo(String repo) {
        return repo.toLowerCase().replaceFirst("^(https?://)?(www\\.)?github\\.com/", "");
    }

}
