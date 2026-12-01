package csc207.g2.entities;

/**
 * Value object identifying the assignment or custom task linked to a Pomodoro session.
 */
public record PomodoroTaskFocus(String taskId, String title, String courseCode) {

    public PomodoroTaskFocus {
        if (taskId == null || taskId.isBlank()) {
            throw new IllegalArgumentException("taskId must not be blank");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        taskId = taskId.strip();
        title = title.strip();
        courseCode = (courseCode != null && !courseCode.isBlank()) ? courseCode.strip() : null;
    }
}
