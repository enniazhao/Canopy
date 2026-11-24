# Issue 10: Course summary & Settings views UI

- **Assignee:** Ennia
- **Labels:** `mvp`, `ui`
- **User Story:** US-7 (UI) & US-1 (Settings/Logout) — *As a student, I want a course summary showing assignment group weights and completion progress, plus a Settings screen to manage my Canvas connection.*
- **Target:** Wed Dec 2

## Goal
Build the two secondary center panels (`CourseSummaryPanel` and `SettingsPanel`) that swap into `DashboardView` from the left sidebar.

## Tasks
- [ ] Create `framework/CourseSummaryPanel.java`:
  - Scrollable list/grid of course cards (one per active course).
  - Each card shows:
    - Course code & title
    - `JProgressBar` showing completion percentage + `"X of Y completed"` label
    - Clean table/list of `AssignmentGroup` rows (`Group Name`, `Weight %`, `Count`)
    - Optional button `"View course tasks →"` that jumps back to the Task List filtered to that course.
- [ ] Create `framework/SettingsPanel.java`:
  - Display current Canvas URL and masked API token.
  - Form to update Canvas URL / API token & save (`Save Changes` button).
  - Dark Mode toggle (`Theme.setDark(...)`) + link to `DesignSystemView` (optional/dev reference).
  - `Log Out` button (calls `onLogout` callback to clear `../../run/config.json` and return to `LoginView`).

## Acceptance Criteria
- Both panels render cleanly with mock data and update when passed real data.
- `SettingsPanel` supports updating credentials and logging out cleanly.
- Works in both Light Mode and Dark Mode.
