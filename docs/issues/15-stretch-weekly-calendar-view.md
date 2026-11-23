# Issue 15: Stretch — Weekly calendar / timeline view

- **Assignee:** Ennia
- **Labels:** `stretch`, `ui`
- **User Story:** US-S3 — *As a student, I want a weekly calendar view of my upcoming deadlines.*
- **Target:** Stretch (after MVP #07, #08, #10 are merged)

## Goal
Add a visual `"This Week"` view accessible from the left sidebar that groups upcoming assignments and custom tasks by day (Mon–Sun) with `< Prev Week` / `Next Week >` navigation.

## Tasks
- [ ] Create `framework/WeeklyCalendarPanel.java`:
  - 7-column layout (Mon–Sun) showing the date header and a vertical stack of task chips due that day.
  - `< Previous`, `Today`, `Next >` week navigation buttons.
  - Clicking any task chip opens/highlights it in `TaskDetailPanel`.
- [ ] Add `"This Week"` entry to `DashboardView`'s left sidebar.

## Acceptance Criteria
- Displays current week's due dates accurately and highlights today's column.
- Works in both Light Mode and Dark Mode.
