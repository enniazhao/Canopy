# Issue 01: Add JUnit 5, shared entities, and DAO interfaces

- **Assignee:** Evan
- **Labels:** `mvp`, `foundation`, `backend`
- **Target:** Mon Nov 23 – Tue Nov 24 (unblocks everyone else)

## Goal
Set up the shared contracts (entities + data access interfaces + JUnit 5) so all 5 teammates can build their MVP features in parallel with minimal merge conflicts.

## Tasks
- [ ] Add `junit-jupiter` (JUnit 5) test dependency and `maven-surefire-plugin` to `pom.xml`.
- [ ] Update `entities/Assignment.java` to include:
  - `htmlUrl` (`@SerializedName("html_url")`)
  - `courseId` (`@SerializedName("course_id")`)
  - `submitted` (boolean, derived from Canvas submission status)
  - `groupWeight` (float, from its parent `AssignmentGroup`)
- [ ] Add `entities/CustomTask.java` (`id`, `title`, `notes`, `dueDate`, `courseId`, `completed`).
- [ ] Add `entities/LocalTaskData.java` (`completedAssignmentIds` set + `customTasks` list) for JSON persistence.
- [ ] Flesh out `entities/Criteria.java` fields (`courseId`, `statusFilter`, `searchQuery`, `sortOption`).
- [ ] Define DAO interfaces in `usecase/`:
  - `ConfigDataAccessInterface` (`loadConfig()`, `saveConfig(Configuration)`, `clearConfig()`)
  - `LocalTaskDataAccessInterface` (`loadLocalData()`, `saveLocalData(LocalTaskData)`)
  - Update `CanvasDataAccessInterface` with `testConnection()` (or `validateCredentials(Configuration)`).
- [ ] Add `adapters/ViewModel.java` and `adapters/ViewManagerModel.java` using `PropertyChangeSupport` (Observer pattern).

## Acceptance Criteria
- `mvn test` runs and passes cleanly with a sample sanity test.
- All teammates can pull `main` and compile against the shared entities & interfaces immediately.
