package csc207.g2.usecase.pomodoro;

import csc207.g2.entities.PomodoroMode;
import csc207.g2.entities.PomodoroSession;
import csc207.g2.entities.PomodoroTaskFocus;

import java.util.Objects;
import java.util.Optional;

/**
 * Coordinates the {@link PomodoroSession} entity, 1-second {@link PomodoroTicker},
 * and {@link PomodoroOutputBoundary} presenter.
 */
public class PomodoroInteractor implements PomodoroInputBoundary {

    private final PomodoroSession session;
    private final PomodoroTicker ticker;
    private final PomodoroOutputBoundary presenter;

    public PomodoroInteractor(PomodoroTicker ticker, PomodoroOutputBoundary presenter) {
        this(new PomodoroSession(), ticker, presenter);
    }

    public PomodoroInteractor(PomodoroSession session,
                              PomodoroTicker ticker,
                              PomodoroOutputBoundary presenter) {
        this.session = Objects.requireNonNull(session, "session must not be null");
        this.ticker = Objects.requireNonNull(ticker, "ticker must not be null");
        this.presenter = Objects.requireNonNull(presenter, "presenter must not be null");
    }

    @Override
    public void start() {
        if (session.isRunning()) {
            return;
        }
        session.start();
        ticker.start(this::onTick);
        present(null);
    }

    @Override
    public void pause() {
        if (!session.isRunning()) {
            return;
        }
        session.pause();
        ticker.stop();
        present(null);
    }

    @Override
    public void toggleStartPause() {
        if (session.isRunning()) {
            pause();
        } else {
            start();
        }
    }

    @Override
    public void reset() {
        session.reset();
        ticker.stop();
        present(null);
    }

    @Override
    public void switchMode(PomodoroSwitchModeInputData inputData) {
        if (inputData == null || inputData.phase() == null) {
            return;
        }
        if (session.isRunning()) {
            // Ignore accidental clicks mid-session, and re-present so the UI snaps back to the real mode.
            present(null);
            return;
        }
        session.switchMode(inputData.phase().toEntity());
        ticker.stop();
        present(null);
    }

    @Override
    public void adjustDuration(PomodoroPhase phase, int deltaMinutes) {
        if (phase == null) {
            return;
        }
        if (session.adjustDuration(phase.toEntity(), deltaMinutes * 60)) {
            present(null);
        }
    }

    @Override
    public void selectTask(PomodoroSelectTaskInputData inputData) {
        if (inputData == null
                || inputData.taskId() == null || inputData.taskId().isBlank()
                || inputData.taskTitle() == null || inputData.taskTitle().isBlank()) {
            return;
        }
        PomodoroTaskFocus focus = new PomodoroTaskFocus(
                inputData.taskId(), inputData.taskTitle(), inputData.courseCode());
        if (inputData.force()) {
            session.focusTask(focus);
            present(null);
        } else if (session.focusTaskIfUnboundOrIdle(focus)) {
            present(null);
        }
    }

    @Override
    public void clearTaskIfDeleted(String taskId) {
        if (session.clearFocusedTaskIfMatches(taskId)) {
            present(null);
        }
    }

    @Override
    public void clearFocusedTask() {
        if (session.getFocusedTask() != null) {
            session.focusTask(null);
            present(null);
        }
    }

    @Override
    public void publishCurrentState() {
        present(null);
    }

    private void onTick() {
        if (!session.isRunning()) {
            ticker.stop();
            return;
        }
        Optional<PomodoroMode> completed = session.tick();
        if (completed.isPresent()) {
            ticker.stop();
            present(PomodoroPhase.fromEntity(completed.get()));
        } else {
            present(null);
        }
    }

    private void present(PomodoroPhase completedPhase) {
        PomodoroTaskFocus task = session.getFocusedTask();
        presenter.present(new PomodoroOutputData(
                PomodoroPhase.fromEntity(session.getMode()),
                session.getRemainingSeconds(),
                session.getTotalSecondsForCurrentMode(),
                session.durationFor(PomodoroMode.WORK),
                session.durationFor(PomodoroMode.BREAK),
                session.isRunning(),
                session.getCompletedWorkSessions(),
                task != null ? task.taskId() : null,
                task != null ? task.title() : null,
                task != null ? task.courseCode() : null,
                completedPhase));
    }
}
