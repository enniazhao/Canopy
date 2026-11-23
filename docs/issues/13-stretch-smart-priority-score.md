# Issue 13: Stretch — Smart Priority Score sorting strategy

- **Assignee:** Attic
- **Labels:** `stretch`, `backend`, `design-pattern`
- **User Story:** US-S1 — *As a student, I want assignments ranked by a Smart Priority Score (urgency + weight) so I know what to work on next.*
- **Target:** Stretch (after MVP #05 is merged)

## Goal
Add a pure-Java "Smart Priority" sorting mode that plugs directly into the existing `SortStrategy` interface (zero modifications to `FilterSortTasksInteractor` — a showcase example of the Open/Closed Principle!).

## Tasks
- [ ] Create `SortByPriority implements SortStrategy` in `usecase/filter_sort/`:
  - Compute a transparent score combining:
    - **Urgency:** higher score as `dueDate` gets closer (overdue gets top urgency boost; no due date gets lowest).
    - **Impact:** higher score for higher `groupWeight` / `points`.
  - Completed items always sort to the bottom.
- [ ] Add `"Priority (Recommended)"` option to the sort dropdown in `TaskListPanel` / `Criteria`.
- [ ] Write JUnit 5 unit tests verifying high-weight + soon-due beats low-weight + far-due, overdue handling, and null due date handling.

## Acceptance Criteria
- Selecting `"Priority"` in the UI immediately re-ranks the list sensibly.
- All unit tests pass.
