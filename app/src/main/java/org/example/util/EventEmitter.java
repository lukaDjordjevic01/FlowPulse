package org.example.util;

import org.example.enums.JobEventType;
import org.example.enums.RunEventType;
import org.example.enums.StepEventType;
import org.example.model.github.WorkflowJob;
import org.example.model.github.WorkflowRun;
import org.example.model.github.WorkflowStep;

import java.time.Instant;

public class EventEmitter {

    private static final String RESET = "\u001B[0m";
    private static final String DIM = "\u001B[2m";

    private static final String BLUE = "\u001B[34m";
    private static final String CYAN = "\u001B[36m";
    private static final String PURPLE = "\u001B[35m";

    private static final String GREEN = "\u001B[32m";
    private static final String RED = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";


    public static void emitRunEvent(WorkflowRun r, RunEventType type) {
        switch (type) {
            case QUEUED -> printRun(
                    r.getCreatedAt(),
                    "queued",
                    null,
                    r
            );

            case STARTED -> printRun(
                    r.getRunStartedAt(),
                    "started",
                    null,
                    r
            );

            case COMPLETED -> {
                String conclusion = r.getConclusion() != null ? r.getConclusion() : "-";
                String color = colorForConclusion(conclusion);
                printRun(
                        r.getUpdatedAt(),
                        conclusion,
                        color,
                        r
                );
            }
        }
    }

    public static void emitJobEvent(WorkflowJob job, JobEventType type) {
        switch (type) {
            case STARTED -> printJob(
                    job.getStartedAt(),
                    "started",
                    null,
                    job.getRunId(),
                    job
            );

            case COMPLETED -> {
                String conclusion = job.getConclusion() != null ? job.getConclusion() : "-";
                String color = colorForConclusion(conclusion);
                printJob(
                        job.getCompletedAt(),
                        conclusion,
                        color,
                        job.getRunId(),
                        job
                );
            }
        }
    }

    public static void emitStepEvent(WorkflowJob job, WorkflowStep step, StepEventType type) {
        switch (type) {
            case STARTED -> printStep(
                    step.getStartedAt(),
                    "started",
                    null,
                    job.getRunId(),
                    job,
                    step
            );

            case COMPLETED -> {
                String conclusion = step.getConclusion() != null ? step.getConclusion() : "-";
                String color = colorForConclusion(conclusion);
                printStep(
                        step.getCompletedAt(),
                        conclusion,
                        color,
                        job.getRunId(),
                        job,
                        step
                );
            }
        }
    }



    private static void printJob(Instant t, String actionOrResult, String actionColorOrNull, long runId, WorkflowJob job) {
        Instant ts = (t != null) ? t : Instant.now();

        String coloredAction = actionColorOrNull == null
                ? actionOrResult
                : actionColorOrNull + actionOrResult + RESET;

        System.out.printf(
                "%s%s%s  %sJOB%s   %-8s run=%d jobId=%d job=\"%s\"%n",
                DIM, ts, RESET,
                CYAN, RESET,
                coloredAction,
                runId,
                job.getId(),
                job.getName()
        );
    }

    private static void printStep(
            Instant t,
            String actionOrResult,
            String actionColorOrNull,
            long runId,
            WorkflowJob job,
            WorkflowStep step
    ) {
        Instant ts = (t != null) ? t : Instant.now();

        String coloredAction = actionColorOrNull == null
                ? actionOrResult
                : actionColorOrNull + actionOrResult + RESET;

        System.out.printf(
                "%s%s%s  %sSTEP%s  %-8s run=%d jobId=%d job=\"%s\" step=%02d:\"%s\"%n",
                DIM, ts, RESET,
                PURPLE, RESET,
                coloredAction,
                runId,
                job.getId(),
                job.getName(),
                step.getNumber(),
                step.getName()
        );
    }


    private static String colorForConclusion(String conclusion) {
        return switch (conclusion) {
            case "success" -> GREEN;
            case "failure" -> RED;
            case "cancelled" -> YELLOW;
            default -> YELLOW;
        };
    }

    private static void printRun(Instant t, String actionOrResult, String actionColorOrNull, WorkflowRun r) {
        String coloredAction = actionColorOrNull == null
                ? actionOrResult
                : actionColorOrNull + actionOrResult + RESET;

        System.out.printf(
                "%s%s%s  %sRUN%s   %-8s run=%d wf=\"%s\" branch=%s sha=%s%n",
                DIM, t, RESET,
                BLUE, RESET,
                coloredAction,
                r.getId(),
                r.getName(),
                r.getHeadBranch(),
                shortSha(r.getHeadSha())
        );
    }

    private static String shortSha(String sha) {
        if (sha == null) return "-";
        return sha.length() <= 7 ? sha : sha.substring(0, 7);
    }

}
