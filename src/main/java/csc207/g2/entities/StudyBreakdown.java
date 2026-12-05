package csc207.g2.entities;

import java.util.List;

/**
 * Structured study plan produced by an LLM for an assignment: a brief overview,
 * an overall effort estimate in minutes, and an ordered list of study subtasks.
 */
public record StudyBreakdown(String summary, int totalEstimatedMinutes, List<StudySubtask> subtasks) {

    public StudyBreakdown {
        summary = summary == null ? "" : summary.strip();
        subtasks = subtasks == null ? List.of() : List.copyOf(subtasks);
        int computedTotal = subtasks.stream().mapToInt(StudySubtask::estimatedMinutes).sum();
        totalEstimatedMinutes = totalEstimatedMinutes > 0 ? totalEstimatedMinutes : computedTotal;
    }
}
