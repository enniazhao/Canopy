# Issue 04: Course summary & grade weight breakdown use case

- **Assignee:** Bernice
- **Labels:** `mvp`, `backend`
- **User Story:** US-7 — *As a student, I want a course summary showing assignment group weights and completion progress per course.*
- **Target:** Tue Dec 1

## Goal
Build the backend use case that summarizes each course's workload and grade weights using the `AssignmentGroup` and `Assignment` entities plus local completion state.

## Tasks
- [ ] Create `usecase/course_summary/` package:
  - `CourseSummaryInteractor`
  - Output data model (`CourseSummaryItem` / `GroupBreakdown`):
    - Course code & title
    - Total assignments, completed count (Canvas submitted OR locally checked off), remaining count
    - Completion percentage (0–100%)
    - List of assignment groups with `groupName`, `weight` (%), and count of assignments in that group
- [ ] Handle edge cases cleanly:
  - Courses with 0 assignments (0% completion, no divide-by-zero!)
  - Courses where assignment groups have 0% weights (unweighted courses)
- [ ] Write JUnit 5 unit tests covering normal courses, 0-assignment courses, and mixed Canvas-submitted + locally-completed assignments.

## Acceptance Criteria
- Given a list of `Course` objects and locally completed assignment IDs, the interactor produces accurate per-course summaries and group weight breakdowns.
- No Swing or OkHttp imports in `usecase/course_summary/`.
- All unit tests pass with `mvn test`.
