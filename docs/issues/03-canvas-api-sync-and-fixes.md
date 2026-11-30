# Issue 03: Fix Canvas API client & build Canvas sync use case

- **Assignee:** Bernice
- **Labels:** `mvp`, `backend`
- **User Story:** US-2 — *As a student, I want Canopy to fetch my Canvas courses, assignment groups, assignments, and submission status automatically.*
- **Target:** Fri Nov 27

## Goal
Harden `CanvasDataAccess.java` so it reliably fetches real Quercus/Canvas data without crashing, and wrap it in a clean `SyncCanvasUseCase` that loads all courses and assignments.

## Tasks
- [ ] Fix `framework/CanvasDataAccess.java`:
  - Ensure URLs always start with `https://` (e.g., `q.utoronto.ca` → `https://q.utoronto.ca/api/v1/...`).
  - Reuse one `OkHttpClient` instance instead of creating a new one per request.
  - Check HTTP status codes (`!response.isSuccessful()`) and throw a clear checked/runtime exception (e.g., `CanvasApiException`) for 401 Unauthorized or network errors.
  - Use `?enrollment_state=active&per_page=100` for courses and `&per_page=100` for assignment groups so items aren't cut off at Canvas's default page size of 10.
  - Parse `submission.workflow_state` (`"submitted"` or `"graded"`) into `Assignment.submitted` and populate `courseId` & `groupWeight` on each `Assignment`.
  - Implement `validateCredentials(Configuration)` (e.g., call `/api/v1/users/self`).
- [ ] Create `usecase/sync/` package:
  - `SyncCoursesInteractorTest` (fetches active courses, fetches assignment groups for each course, attaches groups to courses, returns full list of courses & flattened assignments).
  - Gracefully skip/handle courses that return 403/404 or have no assignments.
- [ ] Write JUnit 5 unit tests for `SyncCoursesInteractorTest` using a fake `CanvasDataAccessInterface` (happy path, empty courses, API failure).

## Acceptance Criteria
- Calling `CanvasDataAccess` with a real Quercus token fetches active courses and assignments with due dates, weights, URLs, and submission statuses.
- Bad API token or offline network produces a clean error message instead of an unhandled crash.
- Unit tests pass with `mvn test`.
