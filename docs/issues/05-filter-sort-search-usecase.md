# Issue 05: Filter, sort (Strategy pattern), and search use case

- **Assignee:** Attic
- **Labels:** `mvp`, `backend`, `design-pattern`
- **User Story:** US-3 — *As a student, I want to filter, sort, and search my assignments so I can quickly find what's due soon.*
- **Target:** Mon Nov 30

## Goal
Implement the core filtering, keyword searching, and **Strategy pattern** sorting logic so students can slice their to-do list cleanly. This directly demonstrates SOLID (Open/Closed Principle) and Design Patterns for CSC207 grading!

## Tasks
- [ ] Define `SortStrategy` interface in `usecase/filter_sort/`:
  - `SortByDueDate` (earliest due date first; items with no due date placed at the bottom)
  - `SortByWeight` (highest assignment group weight first; custom tasks/0% at the bottom)
  - `SortByName` (alphabetical A–Z, case-insensitive)
- [ ] Build `FilterSortTasksInteractor` using `Criteria`:
  - **Course filter:** All courses, or a specific `courseId`, or Custom Tasks only.
  - **Status filter:** `ALL`, `UPCOMING` (not completed & due in future or no due date), `OVERDUE` (not completed & due in past), `COMPLETED` (Canvas submitted OR locally checked off).
  - **Search query:** Case-insensitive substring match against task title and course code/title.
  - **Sort:** Delegates ordering to the selected `SortStrategy`.
- [ ] Parse ISO-8601 Canvas due dates (`Instant` / `ZonedDateTime`) safely without crashing on `null` or malformed strings.
- [ ] Write thorough JUnit 5 unit tests covering each filter, search, each `SortStrategy`, null due dates, and combined criteria.

## Acceptance Criteria
- Adding a new sort mode (like Stretch #13 Smart Priority) requires **zero changes** to `FilterSortTasksInteractor` — just a new `SortStrategy` class (Open/Closed Principle!).
- No Swing or OkHttp imports in `usecase/filter_sort/`.
- All unit tests pass with `mvn test`.
