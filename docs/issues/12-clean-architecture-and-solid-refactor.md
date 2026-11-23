# Issue 12: Full Clean Architecture, SOLID & test coverage audit

- **Assignee:** Evan
- **Labels:** `refactor`, `clean-architecture`, `testing`
- **Target:** Sat Dec 5 – Sun Dec 6 (Final submission: Mon Dec 7)

## Goal
After Friday's working demo, refactor any shortcuts teammates took into strict, textbook CSC207 Clean Architecture + SOLID principles, and polish the repo for final grading and presentation.

## Tasks
- [ ] **Dependency Rule Audit:**
  - Verify `entities` has zero imports from `usecase`, `adapters`, or `framework`.
  - Verify `usecase` has zero imports from `adapters`, `framework`, `javax.swing`, or `okhttp3`.
  - Document the conscious trade-off of keeping Gson `@SerializedName` on Canvas entities (and note extracting API DTOs as a future improvement for the presentation!).
- [ ] **Standardize Clean Architecture Layers:**
  - Ensure every MVP use case follows `Controller -> InputBoundary -> Interactor -> OutputBoundary -> Presenter -> ViewModel` cleanly.
  - Ensure all Views observe ViewModels via `PropertyChangeListener` (Observer pattern) and use `ViewManagerModel` for view switching.
  - Remove dead/stub code (e.g., empty `adapters/Controller.java`, commented-out blocks in `CanvasDataAccess.java`).
- [ ] **Testing & Code Quality:**
  - Confirm JUnit 5 tests exist and pass for every Interactor and `SortStrategy` (`mvn test`).
  - Add concise Javadocs on public interfaces/classes and update `README.md` with setup instructions, architecture diagram, and design patterns used.
- [ ] **Presentation Prep:**
  - Prepare clear talking points for: Clean Architecture diagram, SOLID examples (DIP via DAO interfaces, OCP via `SortStrategy`, SRP per use case), Design Patterns (Observer, Strategy, Builder, Adapter), and future improvements.

## Acceptance Criteria
- `mvn clean test` passes 100%.
- Clean, textbook CSC207 package layout ready for TA inspection and Monday Dec 7 submission.
