package csc207.g2.usecase.ai;

import csc207.g2.entities.StudySubtask;

/** Use-case DTO for a single AI-suggested study subtask, keeping entities inside the inner layers. */
public record SuggestedSubtaskData(String title, String notes, int estimatedMinutes) {

    public static SuggestedSubtaskData of(StudySubtask subtask) {
        return new SuggestedSubtaskData(subtask.title(), subtask.notes(), subtask.estimatedMinutes());
    }
}
