package csc207.g2.framework.llm;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import csc207.g2.entities.StudyBreakdown;
import csc207.g2.entities.StudySubtask;
import csc207.g2.usecase.ai.LlmServiceException;

import java.util.ArrayList;
import java.util.List;

/**
 * Parses an LLM JSON response into a {@link StudyBreakdown} entity, tolerating markdown code fences
 * or extra surrounding prose when a model does not strictly follow JSON-only formatting.
 */
public class StudyBreakdownJsonParser {

    private static final Gson GSON = new Gson();

    public StudyBreakdown parse(String rawResponse) {
        if (rawResponse == null || rawResponse.isBlank()) {
            throw new LlmServiceException("The AI model returned an empty response.");
        }

        String json = extractJsonObject(rawResponse);
        BreakdownPayload payload;
        try {
            payload = GSON.fromJson(json, BreakdownPayload.class);
        } catch (JsonParseException e) {
            throw new LlmServiceException("Couldn't parse the AI study breakdown response.", e);
        }

        if (payload == null || payload.subtasks == null || payload.subtasks.isEmpty()) {
            throw new LlmServiceException("The AI response did not contain any subtasks.");
        }

        List<StudySubtask> subtasks = new ArrayList<>();
        for (SubtaskPayload step : payload.subtasks) {
            if (step == null || step.title == null || step.title.isBlank()) {
                continue;
            }
            int minutes = step.estimatedMinutes != null ? Math.max(0, step.estimatedMinutes) : 0;
            subtasks.add(new StudySubtask(step.title, step.notes, minutes));
        }

        if (subtasks.isEmpty()) {
            throw new LlmServiceException("The AI response did not contain any usable subtasks.");
        }

        int totalMinutes = payload.totalEstimatedMinutes != null ? Math.max(0, payload.totalEstimatedMinutes) : 0;
        return new StudyBreakdown(payload.summary, totalMinutes, subtasks);
    }

    static String extractJsonObject(String raw) {
        String trimmed = raw.strip();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            int closingFence = trimmed.lastIndexOf("```");
            if (firstNewline > 0 && closingFence > firstNewline) {
                trimmed = trimmed.substring(firstNewline + 1, closingFence).strip();
            }
        }
        int start = trimmed.indexOf('{');
        int end = trimmed.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return trimmed.substring(start, end + 1);
        }
        return trimmed;
    }

    private static final class BreakdownPayload {
        String summary;
        Integer totalEstimatedMinutes;
        List<SubtaskPayload> subtasks;
    }

    private static final class SubtaskPayload {
        String title;
        String notes;
        Integer estimatedMinutes;
    }
}
