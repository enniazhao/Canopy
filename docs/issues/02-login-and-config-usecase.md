# Issue 02: Login & config persistence use case (Clean Architecture template)

- **Assignee:** Evan
- **Labels:** `mvp`, `backend`, `ui`
- **User Story:** US-1 — *As a student, I want to log in with my Canvas domain & API token and stay logged in between sessions.*
- **Target:** Tue Nov 24

## Goal
Move the login/config-saving logic currently hardcoded in `Main.java` into a proper CSC207 Clean Architecture use case. This will also serve as the **reference example** in the repo for teammates.

## Tasks
- [ ] Create `framework/JsonConfigDataAccess.java` implementing `ConfigDataAccessInterface` (reads/writes `../../run/config.json` with Gson).
- [ ] Create `usecase/login/` package:
  - `LoginInputBoundary`, `LoginInputData`, `LoginOutputBoundary`, `LoginOutputData`, `LoginInteractor`
  - Validate non-empty URL & token, normalize domain (strip `https://` and trailing `/`), verify credentials via `CanvasDataAccessInterface`, and save config.
- [ ] Create `adapters/login/`:
  - `LoginController`, `LoginPresenter`, `LoginViewModel`, `LoginState`
- [ ] Update `LoginView.java` to display inline validation/error messages from `LoginViewModel` (instead of `JOptionPane` in `Main.java`).
- [ ] Support auto-login on startup if a valid `../../run/config.json` already exists.
- [ ] Write JUnit 5 unit tests for `LoginInteractor` (empty fields, invalid token, valid login).

## Acceptance Criteria
- Entering an empty or invalid token shows a clear error on `LoginView`.
- Entering valid Canvas credentials saves `../../run/config.json` and triggers switching to the Dashboard view.
- Restarting the app skips the login screen when `../../run/config.json` is valid.
- All `LoginInteractor` tests pass without making real network calls.
