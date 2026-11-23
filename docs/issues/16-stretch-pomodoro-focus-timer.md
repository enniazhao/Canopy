# Issue 16: Stretch — Pomodoro focus timer linked to selected task

- **Assignee:** Chris
- **Labels:** `stretch`, `ui`, `backend`
- **User Story:** US-S4 — *As a student, I want a Pomodoro timer attached to a task to stay focused.*
- **Target:** Stretch (after MVP #06 & #09 are merged)

## Goal
Add a compact 25-minute focus / 5-minute break Pomodoro timer to `TaskDetailPanel` (or a mini bar in `DashboardView`) tied to the currently selected assignment or custom task.

## Tasks
- [ ] Create simple timer state logic (`PomodoroSession` entity / helper: `25:00` work, `05:00` break, start/pause/reset, completed session count) with unit tests.
- [ ] Add a compact `PomodoroPanel` using `javax.swing.Timer` (1-second ticks) with Start/Pause, Reset, and Work/Break mode switch.
- [ ] Show which task the timer is currently focusing on and display a subtle notification when a session completes.

## Acceptance Criteria
- Countdown updates smoothly every second without freezing the UI.
- Switching views in the sidebar keeps the timer running cleanly.
