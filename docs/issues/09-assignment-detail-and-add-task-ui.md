# Issue 09: Assignment detail pane & Add Custom Task modal UI

- **Assignee:** Chris
- **Labels:** `mvp`, `ui`
- **User Story:** US-5 & US-4 (UI) — *As a student, I want to click an assignment to see full details and open it directly in Canvas, and open a simple form to add a custom task.*
- **Target:** Tue Dec 1

## Goal
Build the right-hand `TaskDetailPanel` and the `AddTaskDialog` popup modal using FlatLaf styling consistent with `DesignSystemView`.

## Tasks
- [ ] Create `framework/TaskDetailPanel.java`:
  - Empty state when no task is selected (`"Select an assignment to view details"`).
  - When a Canvas assignment is selected, show:
    - Course badge & title (`h2`)
    - Due date, points possible, assignment group weight (`%`), and submission status (`Submitted` / `Not submitted`)
    - Scrollable description area (strip basic HTML tags from Canvas's HTML description so it reads cleanly!)
    - `Open in Canvas` button (opens `htmlUrl` via `Desktop.getDesktop().browse(...)`, with graceful error handling)
    - `Mark Complete` / `Mark Incomplete` toggle button
  - When a Custom Task is selected, show title, due date, notes, `Mark Complete` button, and `Delete Task` button.
- [ ] Create `framework/AddTaskDialog.java` (`JDialog` modal):
  - Fields: Title (required), Due Date (optional, simple `YYYY-MM-DD` placeholder/validation), Course dropdown (`Personal` or any synced course), Notes (`JTextArea`).
  - `Cancel` and `Add Task` (primary) buttons; calls `onSubmit` callback with the entered values.

## Acceptance Criteria
- Clicking any assignment row populates `TaskDetailPanel` cleanly without overflowing horizontally.
- `Open in Canvas` launches the system browser to the assignment's Canvas URL.
- Submitting `AddTaskDialog` validates empty title and invokes the creation callback.
- Looks clean in both Light Mode and Dark Mode.
