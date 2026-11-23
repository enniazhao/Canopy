# Issue 06: Local completion checkboxes & custom tasks storage + use cases

- **Assignee:** Chris
- **Labels:** `mvp`, `backend`
- **User Story:** US-4 — *As a student, I want to check off tasks locally and add/delete my own personal to-dos saved on disk.*
- **Target:** Fri Nov 27

## Goal
Build local JSON persistence (`tasks.json`) and the use cases to toggle completion on any task (Canvas or custom) and add/delete custom personal tasks.

## Tasks
- [ ] Create `framework/JsonLocalTaskDataAccess.java` implementing `LocalTaskDataAccessInterface`:
  - Reads/writes `LocalTaskData` (`completedAssignmentIds` + `customTasks`) to a local JSON file (e.g., `tasks.json`, added to `.gitignore`).
  - If the file doesn't exist yet, returns empty `LocalTaskData` cleanly (no crash on first launch).
- [ ] Create `usecase/local_tasks/` package:
  - `ToggleCompletionInteractor`: toggles a Canvas assignment ID in `completedAssignmentIds` OR flips `completed` on a `CustomTask`, then saves.
  - `AddCustomTaskInteractor`: validates non-empty title, generates a unique ID (`UUID`), adds to `customTasks`, and saves.
  - `DeleteCustomTaskInteractor`: removes a custom task by ID and saves.
- [ ] Write JUnit 5 unit tests for all three interactors using an in-memory fake `LocalTaskDataAccessInterface`.

## Acceptance Criteria
- Checking off an assignment or adding/deleting a custom task persists to `tasks.json` and survives app restarts.
- Empty task titles are rejected with a clear validation message.
- All unit tests pass with `mvn test`.
