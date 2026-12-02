package csc207.g2.adapters.pomodoro;

import csc207.g2.usecase.pomodoro.PomodoroOutputBoundary;
import csc207.g2.usecase.pomodoro.PomodoroOutputData;
import csc207.g2.usecase.pomodoro.PomodoroPhase;
import lombok.RequiredArgsConstructor;

/**
 * Formats Pomodoro use-case snapshots into UI-ready {@link PomodoroState} objects for {@link PomodoroViewModel}.
 */
@RequiredArgsConstructor
public class PomodoroPresenter implements PomodoroOutputBoundary {

    private final PomodoroViewModel viewModel;

    @Override
    public void present(PomodoroOutputData outputData) {
        int remaining = Math.max(0, outputData.remainingSeconds());
        int total = outputData.totalSeconds();
        double progress = total > 0
                ? Math.max(0.0, Math.min(1.0, (double) (total - remaining) / total))
                : 0.0;

        String formattedTime = formatSeconds(remaining);
        String sessionLabel = formatSessionCount(outputData.completedSessions());
        String focusedLabel = formatFocusedTask(outputData.focusedCourseCode(), outputData.focusedTaskTitle());
        String notification = formatCompletionNotification(
                outputData.completedPhase(), outputData.focusedTaskTitle(), outputData.breakSeconds() / 60);
        boolean workCompleted = outputData.completedPhase() == PomodoroPhase.WORK;

        viewModel.update(new PomodoroState(
                outputData.phase(),
                outputData.workSeconds() / 60,
                outputData.breakSeconds() / 60,
                formattedTime,
                progress,
                outputData.running(),
                outputData.completedSessions(),
                sessionLabel,
                outputData.focusedTaskId(),
                focusedLabel,
                notification,
                workCompleted));
    }

    private static String formatSeconds(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    private static String formatSessionCount(int completedSessions) {
        return completedSessions == 1 ? "1 session" : completedSessions + " sessions";
    }

    private static String formatFocusedTask(String courseCode, String title) {
        if (title == null || title.isBlank()) {
            return null;
        }
        if (courseCode != null && !courseCode.isBlank()) {
            return courseCode + " \u2014 " + title;
        }
        return title;
    }

    private static String formatCompletionNotification(PomodoroPhase completedPhase, String taskTitle,
                                                       int breakMinutes) {
        if (completedPhase == null) {
            return null;
        }
        if (completedPhase == PomodoroPhase.WORK) {
            if (taskTitle != null && !taskTitle.isBlank()) {
                return "Focus session complete for " + taskTitle + "! Time for a " + breakMinutes + "-minute break.";
            }
            return "Focus session complete! Time for a " + breakMinutes + "-minute break.";
        }
        return "Break complete! Ready for the next focus session.";
    }
}
