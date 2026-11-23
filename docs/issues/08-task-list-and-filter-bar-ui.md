# Issue 08: Task list, search bar, and filter/sort controls UI

- **Assignee:** Ennia
- **Labels:** `mvp`, `ui`
- **User Story:** US-3 & US-4 (UI) — *As a student, I want to see my assignments and custom tasks in a scannable list with checkboxes, due-date badges, a search bar, and sort/filter controls.*
- **Target:** Mon Nov 30

## Goal
Build `TaskListPanel` — the main center list where students browse, search, filter, sort, select, and check off their Canvas assignments and personal tasks.

## Tasks
- [ ] Create `framework/TaskListPanel.java`:
  - **Top Toolbar:**
    - Search `JTextField` with placeholder (`"Search assignments..."`)
    - Sort `JComboBox` (`Due Date`, `Weight`, `Name`)
    - Primary button `+ Add Task` (triggers callback to open `AddTaskDialog`)
  - **Scrollable Task List:**
    - Renders each task row cleanly with:
      - Checkbox (`JCheckBox`) to toggle completion locally
      - Task title (strikethrough or muted when completed)
      - Course code tag (e.g., `CSC207` or `Personal`)
      - Formatted due date (highlighted in warning/error color when overdue or due within 24h)
      - Subtle badge if submitted on Canvas (`Submitted`) and weight badge if > 0% (e.g., `20%`)
    - Clicking a row selects it and fires an `onSelectTask` callback so `TaskDetailPanel` updates.
  - **Empty State:** Friendly centered message when no tasks match the current search/filter.
- [ ] Expose a `setTasks(List<...>)` update method so controllers/ViewModels can refresh the list cleanly.

## Acceptance Criteria
- Typing in search, changing sort dropdown, clicking a checkbox, clicking a row, or clicking `+ Add Task` all fire clean callbacks.
- Smooth scrolling with `scrollPane.getVerticalScrollBar().setUnitIncrement(16)`.
- Looks clean in both Light Mode and Dark Mode.
