# Issue 11: Wire all MVP screens & use cases for Friday Dec 4 demo

- **Assignee:** Evan (with Chris & Ennia)
- **Labels:** `mvp`, `integration`
- **Target:** Wed Dec 2 – Thu Dec 3 (Ready for Fri Dec 4 Demo!)

## Goal
Connect all merged MVP components together in `AppBuilder` and `Main.java` so the entire app works end-to-end against real Canvas (`q.utoronto.ca`) data.

## Tasks
- [ ] Create `framework/AppBuilder.java` (Builder pattern) to construct and wire:
  - DAOs: `JsonConfigDataAccess`, `CanvasDataAccess`, `JsonLocalTaskDataAccess`
  - Use Cases: Login, Sync Canvas, Filter/Sort/Search, Toggle Completion, Add/Delete Custom Task, Course Summary
  - Views: `LoginView`, `DashboardView` (`TaskListPanel`, `TaskDetailPanel`, `CourseSummaryPanel`, `SettingsPanel`, `AddTaskDialog`), `DesignSystemView`
- [ ] Run network calls (`SyncCanvas`, `Login` credential check) off the Swing Event Dispatch Thread using `SwingWorker` so the UI never freezes!
- [ ] End-to-end demo smoke test:
  - [ ] Fresh start → Login with Canvas URL + API token → saves `../../run/config.json`
  - [ ] Restart → auto-login directly into Dashboard
  - [ ] Courses & assignments load from Canvas (with due dates, weights, submission status)
  - [ ] Filter by course/status, sort by due date/weight/name, search by keyword
  - [ ] Click assignment → view details → open in Canvas browser
  - [ ] Check off task + add/delete custom task → restart app → changes persist
  - [ ] Open Course Summary → weights & progress bars look accurate
  - [ ] Toggle Dark Mode & test Log Out

## Acceptance Criteria
- Smooth, crash-free end-to-end demo ready on `main` by Thursday night (Dec 3) for Friday's demo.
- `mvn test` passes with zero failures.
