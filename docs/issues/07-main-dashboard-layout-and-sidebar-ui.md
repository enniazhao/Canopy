# Issue 07: Main dashboard workspace & left sidebar navigation UI

- **Assignee:** Ennia
- **Labels:** `mvp`, `ui`
- **User Story:** US-6 — *As a student, I want a clean sidebar dashboard to navigate between All Tasks, Courses, and Settings (with Dark Mode).*
- **Target:** Thu Nov 26

## Goal
Build the main application shell (`DashboardView`) using FlatLaf and our existing `Theme.java` design system: a fixed-width left sidebar and a swappable center/right workspace.

## Tasks
- [ ] Create `framework/DashboardView.java` (`JPanel` with `BorderLayout` or `JSplitPane`):
  - **Left Sidebar (~220px):**
    - App title (`Canopy`) + `Sync` button (with loading indicator/disabled state while syncing)
    - Quick Views: `All Tasks`, `Upcoming`, `Overdue`, `Completed` (showing counts)
    - `COURSES` section: dynamically populated list of course buttons (e.g., `CSC207`, `MAT223`) + `Personal Tasks`
    - Bottom nav: `Course Summary`, `Settings`, and a `Dark Mode` toggle wired to `Theme.setDark(...)`
  - **Center Area:** `CardLayout` that switches cleanly between the Task List + Detail split view, `CourseSummaryPanel`, and `SettingsPanel`.
- [ ] Keep the UI decoupled from API calls: accept simple callbacks (`Consumer<Criteria>`, `Runnable onSync`, etc.) or observe a ViewModel, just like `LoginView.java` does!
- [ ] Support displaying a loading/status banner when Canvas is syncing or when an error occurs.

## Acceptance Criteria
- Sidebar navigation visually highlights the active item and switches center views cleanly.
- Works cleanly in both Light Mode and Dark Mode (`Theme.setDark`).
- Resizes nicely down to the `640x480` minimum window size.
- Contains zero OkHttp / Gson / file I/O imports.
