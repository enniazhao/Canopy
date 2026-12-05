package csc207.g2.adapters.ai;

import csc207.g2.usecase.ai.SuggestedSubtaskData;

/** View-facing representation of one AI-suggested study subtask. */
public record SubtaskSuggestionView(String title, String notes, int estimatedMinutes) {

    public static SubtaskSuggestionView from(SuggestedSubtaskData data) {
        return new SubtaskSuggestionView(data.title(), data.notes(), data.estimatedMinutes());
    }

    public SuggestedSubtaskData toUseCaseData() {
        return new SuggestedSubtaskData(title, notes, estimatedMinutes);
    }

    /** Formats {@code estimatedMinutes} as a compact badge string such as {@code "45 min"} or {@code "1h 30m"}. */
    public String formattedEffort() {
        return formatMinutes(estimatedMinutes);
    }

    public static String formatMinutes(int minutes) {
        if (minutes <= 0) {
            return "";
        }
        if (minutes < 60) {
            return minutes + " min";
        }
        int hours = minutes / 60;
        int remaining = minutes % 60;
        return remaining == 0 ? hours + "h" : hours + "h " + remaining + "m";
    }
}
