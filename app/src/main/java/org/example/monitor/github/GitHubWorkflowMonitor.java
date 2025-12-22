package org.example.monitor.github;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.client.github.GitHubActionsClient;
import org.example.client.github.GitHubApiConfig;
import org.example.enums.JobEventType;
import org.example.enums.RunEventType;
import org.example.enums.StepEventType;
import org.example.model.github.*;
import org.example.monitor.FlowMonitor;
import org.example.util.EventEmitter;
import org.example.util.RepoStateManager;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class GitHubWorkflowMonitor implements FlowMonitor {

    private static final long POLL_INTERVAL_MS = 1000;

    private final GitHubActionsClient client;
    private final String repo;
    private final RepoStateManager stateManager;

    private volatile Boolean running = true;
    private volatile Instant lastPollTime;

    public GitHubWorkflowMonitor(String token, String repo) {
        GitHubApiConfig config = new GitHubApiConfig(token);
        client = new GitHubActionsClient(config);
        stateManager = new RepoStateManager();
        lastPollTime = stateManager.getLastPollTime(repo);
        this.repo = repo;
    }

    @Override
    public void start() {
        registerShutdownHook();
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());

            WorkflowRunsResponse previous = mapper.readValue(
                    client.getWorkflowRuns(repo),
                    WorkflowRunsResponse.class
            );

            Map<Long, WorkflowRun> prevById = indexRunsById(previous);
            Map<Long, Map<Long, WorkflowJob>> prevJobsByRunId = new HashMap<>();
            for (WorkflowRun run : prevById.values()) {
                WorkflowJobsResponse jobsResp = mapper.readValue(
                        client.getJobsForRun(repo, run.getId()),
                        WorkflowJobsResponse.class
                );
                prevJobsByRunId.put(run.getId(), indexJobsById(jobsResp));
            }

            if (lastPollTime != null) { replayCompletionEvents(prevById, prevJobsByRunId, lastPollTime); }

            lastPollTime = Instant.now();

            while (running) {
                Thread.sleep(POLL_INTERVAL_MS);

                WorkflowRunsResponse current = mapper.readValue(
                        client.getWorkflowRuns(repo),
                        WorkflowRunsResponse.class
                );

                Map<Long, WorkflowRun> currById = indexRunsById(current);
                Map<Long, Map<Long, WorkflowJob>> currJobsByRunId = new HashMap<>();
                for (WorkflowRun run : currById.values()) {
                    WorkflowJobsResponse jobsResp = mapper.readValue(
                            client.getJobsForRun(repo, run.getId()),
                            WorkflowJobsResponse.class
                    );
                    currJobsByRunId.put(run.getId(), indexJobsById(jobsResp));
                }


                diffRuns(prevById, currById, prevJobsByRunId, currJobsByRunId);

                prevById = currById;
                prevJobsByRunId = currJobsByRunId;
                lastPollTime = Instant.now();
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            saveState();
        }
    }

    private void registerShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nShutting down gracefully...");
            running = false;
            saveState();
        }));
    }

    private void saveState() {
        System.out.println(this.lastPollTime);
        if (lastPollTime != null) {
            stateManager.saveLastPollTime(repo, lastPollTime);
            System.out.println("State saved for " + repo + " at " + lastPollTime);
        }
    }

    private static void replayCompletionEvents(
            Map<Long, WorkflowRun> runs,
            Map<Long, Map<Long, WorkflowJob>> jobsByRunId,
            Instant since
    ) {
        for (WorkflowRun run : runs.values()) {
            if (run.getUpdatedAt().isBefore(since) && run.getConclusion() != null) continue;
            Map<Long, WorkflowJob> jobs = jobsByRunId.getOrDefault(run.getId(), Map.of());

            EventEmitter.emitRunEvent(run, RunEventType.STARTED);
            for (WorkflowJob job : jobs.values()) {
                EventEmitter.emitJobEvent(job, JobEventType.STARTED);
                if (job.getSteps() != null) {
                    for (WorkflowStep step : job.getSteps()) {
                        EventEmitter.emitStepEvent(job, step, StepEventType.COMPLETED);
                    }
                }

                EventEmitter.emitJobEvent(job, JobEventType.COMPLETED);
            }

            EventEmitter.emitRunEvent(run, RunEventType.COMPLETED);
        }
    }

    private static void diffRuns(
            Map<Long, WorkflowRun> prev,
            Map<Long, WorkflowRun> curr,
            Map<Long, Map<Long, WorkflowJob>> prevJobsByRunId,
            Map<Long, Map<Long, WorkflowJob>> currJobsByRunId
    ) {
        for (WorkflowRun now : curr.values()) {
            WorkflowRun before = prev.get(now.getId());

            if (before == null) {
                EventEmitter.emitRunEvent(now, RunEventType.QUEUED);
                if (now.getRunStartedAt() != null) {
                    EventEmitter.emitRunEvent(now, RunEventType.STARTED);
                }
                diffJobs(Map.of(), currJobsByRunId.get(now.getId()));
                if (now.getConclusion() != null) {
                    EventEmitter.emitRunEvent(now, RunEventType.COMPLETED);
                }
                continue;
            }

            if (before.getRunStartedAt() == null && now.getRunStartedAt() != null) {
                EventEmitter.emitRunEvent(now, RunEventType.STARTED);
            }

            diffJobs(prevJobsByRunId.get(now.getId()), currJobsByRunId.get(now.getId()));

            if (before.getConclusion() == null && now.getConclusion() != null) {
                EventEmitter.emitRunEvent(now, RunEventType.COMPLETED);
            }
        }
    }

    private static void diffJobs(
            Map<Long, WorkflowJob> prevJobs,
            Map<Long, WorkflowJob> currJobs
    ) {
        for (WorkflowJob now : currJobs.values()) {
            WorkflowJob before = prevJobs.get(now.getId());

            if (before == null) {
                if (now.getStartedAt() != null) {
                    EventEmitter.emitJobEvent(now, JobEventType.STARTED);
                }
                diffSteps(Map.of(), indexStepsByNumber(now), now);
                if (now.getConclusion() != null) {
                    EventEmitter.emitJobEvent(now, JobEventType.COMPLETED);
                }
                continue;
            }

            if (before.getStartedAt() == null && now.getStartedAt() != null) {
                EventEmitter.emitJobEvent(now, JobEventType.STARTED);
            }

            diffSteps(indexStepsByNumber(before), indexStepsByNumber(now), now);

            if (before.getConclusion() == null && now.getConclusion() != null) {
                EventEmitter.emitJobEvent(now, JobEventType.COMPLETED);
            }

        }
    }

    private static void diffSteps(
            Map<Integer, WorkflowStep> prev,
            Map<Integer, WorkflowStep> curr,
            WorkflowJob job
    ) {
        for (WorkflowStep now : curr.values()) {
            WorkflowStep before = prev.get(now.getNumber());

            if (before == null) {
                if (now.getStartedAt() != null) {
                    EventEmitter.emitStepEvent(job, now, StepEventType.STARTED);
                }
                if (now.getConclusion() != null) {
                    EventEmitter.emitStepEvent(job, now, StepEventType.COMPLETED);
                }
                continue;
            }

            if (before.getStartedAt() == null && now.getStartedAt() != null) {
                EventEmitter.emitStepEvent(job, now, StepEventType.STARTED);
            }

            if (before.getConclusion() == null && now.getConclusion() != null) {
                EventEmitter.emitStepEvent(job, now, StepEventType.COMPLETED);
            }
        }
    }



    private static Map<Long, WorkflowRun> indexRunsById(WorkflowRunsResponse resp) {
        Map<Long, WorkflowRun> map = new HashMap<>();
        if (resp.getWorkflowRuns() == null) return map;

        for (WorkflowRun r : resp.getWorkflowRuns()) {
            map.put(r.getId(), r);
        }
        return map;
    }

    private static Map<Long, WorkflowJob> indexJobsById(WorkflowJobsResponse resp) {
        Map<Long, WorkflowJob> map = new HashMap<>();
        if (resp == null || resp.getJobs() == null) return map;

        for (WorkflowJob j : resp.getJobs()) {
            map.put(j.getId(), j);
        }
        return map;
    }

    private static Map<Integer, WorkflowStep> indexStepsByNumber(WorkflowJob job) {
        Map<Integer, WorkflowStep> map = new HashMap<>();
        if (job == null || job.getSteps() == null) return map;

        for (WorkflowStep s : job.getSteps()) {
            map.put(s.getNumber(), s);
        }
        return map;
    }


}
