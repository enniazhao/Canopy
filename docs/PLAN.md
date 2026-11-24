# Canopy — Project Plan & PRD

> **Canopy** is a Java Swing desktop app that connects to the Canvas API (e.g., `q.utoronto.ca`) to give students a unified, filterable to-do list of due assignments, course weight breakdowns, and personal tasks.

---

## 1. Deadlines & Strategy

| Milestone | Target Date | Goal |
| :--- | :--- | :--- |
| **Phase 1: Foundation** | **Mon Nov 23 – Tue Nov 24** | Shared entities, DAO interfaces, JUnit 5 setup, and Login reference use case merged to `main`. |
| **Phase 2: MVP Slices** | **Wed Nov 25 – Tue Dec 1** | Each teammate builds & opens PRs for their assigned MVP user stories (with unit tests for backend). |
| **Phase 3: Integration** | **Wed Dec 2 – Thu Dec 3** | Wire all views, use cases, and data access together in `AppBuilder` and bug-fix. |
| **Working Demo** | **Fri Dec 4** | End-to-end working MVP demo ready for class/TA check-in. |
| **CA / SOLID Refactor** | **Sat Dec 5 – Sun Dec 6** | Evan audits and refactors all slices into textbook CSC207 Clean Architecture + SOLID + final polish/stretch goals. |
| **Final Submission** | **Mon Dec 7** | Clean repo, passing tests, polished README, and presentation slides ready. |

> **Beginner-Friendly Workflow:** Per `assignment.md` (*"Messy early code is fine, as long as you refactor it later"*), teammates should focus on getting clean, working, well-tested features merged by **Dec 3**. Stick to the 4 simple rules in Section 5 so Evan can smoothly unify everything into strict Clean Architecture over the Dec 5–6 weekend.

---

## 2. Scope: MVP vs. Stretch Goals

### MVP (Must Ship by Fri Dec 4 for Full Marks)
1. **Canvas Login & Saved Config:** Enter Canvas URL + API token, validate connection, save to `../run/config.json`, auto-login on launch, and log out from Settings.
2. **Canvas Sync:** Fetch active courses, assignment groups (with weights), assignments (due date, points, description, link), and submission status (`submitted`/`graded`).
3. **To-Do List (Canvas + Local):** View all upcoming/overdue/completed assignments alongside custom personal tasks; check off tasks locally (persisted in a local JSON file).
4. **Filter, Sort & Search:** Filter by course or status, sort by due date / weight / name (Strategy pattern), and search by keyword.
5. **Assignment Detail Pane:** Click any item to read its description, due date, points/weight, submission status, and open it in Canvas in the browser.
6. **Course Summary:** View each course's assignment groups, grade weights, and remaining vs. completed assignment counts.

### Stretch Goals (Only After MVP Demo Works)
1. **Smart Priority Score:** New `SortByPriority` strategy ("What should I work on next?") combining due-date urgency and grade weight.
2. **AI Study Assistant:** Pluggable `LlmServiceInterface` (OpenAI / Claude / Gemini) to break an assignment into subtasks and estimate effort.
3. **Weekly Calendar View:** "This Week" timeline grouping upcoming deadlines Mon–Sun.
4. **Pomodoro Focus Timer:** 25/5 focus timer linked to the currently selected task.
5. **Canvas Android Login Flow:** Pore over the Canvas Android app's login/OAuth/SSO flow (`mobile_verify`, token exchange, etc.) to see if Canopy can support one-click school login instead of manual API tokens.

---

## 3. User Stories & Ownership

| ID | User Story | Owner | Phase |
| :--- | :--- | :--- | :--- |
| **US-1** | As a student, I want to log in with my Canvas domain & API token and stay logged in between sessions. | **Evan** | MVP |
| **US-2** | As a student, I want Canopy to fetch my Canvas courses, assignment groups, assignments, and submission status automatically. | **Bernice** | MVP |
| **US-3** | As a student, I want to filter, sort, and search my assignments so I can quickly find what's due soon. | **Attic** | MVP |
| **US-4** | As a student, I want to check off tasks locally and add/delete my own personal to-dos saved on disk. | **Chris** | MVP |
| **US-5** | As a student, I want to click an assignment to see full details and open it directly in Canvas. | **Chris** | MVP |
| **US-6** | As a student, I want a clean sidebar dashboard to navigate between All Tasks, Courses, and Settings (with Dark Mode). | **Ennia** | MVP |
| **US-7** | As a student, I want a course summary showing assignment group weights and completion progress per course. | **Bernice** (logic) + **Ennia** (UI) | MVP |
| **US-S1** | As a student, I want assignments ranked by a Smart Priority Score (urgency + weight). | **Attic** | Stretch |
| **US-S2** | As a student, I want an AI assistant (OpenAI/Claude/Gemini) to break an assignment into study subtasks. | **Evan** | Stretch |
| **US-S3** | As a student, I want a weekly calendar view of my upcoming deadlines. | **Ennia** | Stretch |
| **US-S4** | As a student, I want a Pomodoro timer attached to a task to stay focused. | **Chris** | Stretch |
| **US-S5** | As a student, I want to log into Canvas seamlessly (without manually generating an API token) using a flow adapted from the Canvas Android app. | **Evan** | Stretch |

---

## 4. Screens & UI Layout

Canopy uses FlatLaf (`Theme.java`, Inter font, green `#2E7D5B` accent, light/dark mode).

1. **Login Screen** (`LoginView` — already built): Canvas URL + API key form, error feedback, auto-skips if `../run/config.json` is valid.
2. **Main Dashboard** (`DashboardView` — 3-column desktop workspace):

```text
+-------------------+------------------------------------+---------------------------+
| CANOPY   [Sync]   | [ Search... ] [Status v] [Sort v]  | Assignment Detail Pane    |
|-------------------| [+ Add Task]                       |---------------------------|
| > All Tasks (12)  |------------------------------------| CSC207 — Project Demo     |
|   Upcoming (8)    | [ ] CSC207 Project Demo   Dec 4 20%| Due: Dec 4, 11:59 PM      |
|   Overdue (1)     | [x] MAT223 Quiz 5         Nov 28 5%| Weight: 20% | 100 pts     |
|                   | [ ] Buy notebook (Custom) Dec 1  — | Status: Not submitted     |
| COURSES           |                                    |                           |
|   CSC207          |                                    | Description:              |
|   MAT223          |                                    | Build a Java Swing app... |
|   STA247          |                                    |                           |
|-------------------|                                    | [ Open in Canvas -> ]     |
| Course Summary    |                                    | [ Mark Complete ]         |
| Settings          |                                    | (Stretch: AI Breakdown)   |
| [Dark Mode]       |                                    | (Stretch: Pomodoro Timer) |
+-------------------+------------------------------------+---------------------------+
```

3. **Course Summary View** (`CourseSummaryPanel`): Swaps into the center pane when "Course Summary" is clicked — shows each course's assignment groups, weights, and completion progress bar.
4. **Settings View** (`SettingsPanel`): Swaps into the center pane — edit Canvas URL/token, toggle Dark Mode, or Log Out.
5. **Add Task Modal** (`AddTaskDialog`): Small popup to create a personal to-do (title, due date, optional course, notes).

---

## 5. Architecture Cheat Sheet (Beginner-Friendly)

Canopy follows **CSC207 Clean Architecture**. Dependencies only point **inward**:

```text
framework (Swing Views, OkHttp/JSON DAOs, AppBuilder)
    ↓ calls
adapters (Controllers, Presenters, ViewModels, States)
    ↓ calls
usecase (Interactors, Input/Output Boundaries, DataAccess Interfaces)
    ↓ uses
entities (Plain Java data models: Course, Assignment, CustomTask, Criteria, Configuration)
```

### 4 Golden Rules for Teammates (Before Weekend Refactor)
1. **UI Views (`framework`) never call OkHttp, read files, or compute business logic.** They only display data and call a callback/Controller method when a button is clicked.
2. **Use Cases (`usecase`) never import `javax.swing.*`, `okhttp3.*`, or `java.io.File`.** They take data in, call a `...DataAccessInterface`, and return/pass results out. This makes them easy to unit test with JUnit!
3. **Data Access (`framework`) implements an interface from `usecase`.** That way unit tests can pass in a tiny fake in-memory DAO instead of calling the real Canvas API.
4. **Entities (`entities`) are simple data classes.** *(Trade-off note: we keep Gson `@SerializedName` annotations on existing Canvas entities for simplicity and fast MVP delivery; we will call this out in our presentation as a conscious trade-off and future improvement to extract separate API DTOs.)*

### Design Patterns We Use (for Grading & Presentation)
- **Observer (`PropertyChangeSupport` / `PropertyChangeListener`):** ViewModels notify Swing Views automatically when state changes.
- **Strategy:** `SortStrategy` interface (`SortByDueDate`, `SortByWeight`, `SortByName`, and stretch `SortByPriority`) + pluggable `LlmServiceInterface` providers.
- **Builder:** `AppBuilder` wires all Views, Controllers, Presenters, Interactors, and DAOs cleanly in `Main`.
- **Adapter:** `CanvasDataAccess` adapts the Canvas REST API to `CanvasDataAccessInterface` (and `OpenAiAdapter`/`ClaudeAdapter`/`GeminiAdapter` for stretch).

---

## 6. Package & Class Map

Base package: `csc207.g2`

| Layer / Package | Existing Classes | New / Updated Classes |
| :--- | :--- | :--- |
| **`entities`** | `Course`, `AssignmentGroup`, `Assignment`, `Criteria`, `Configuration` | Update `Assignment` (`courseId`, `htmlUrl`, `submitted`, `groupWeight`); fill in `Criteria`; add `CustomTask`, `TaskItem` (unified view/display item or interface), `LocalTaskData` |
| **`usecase`** | `CanvasDataAccessInterface` | `ConfigDataAccessInterface`, `LocalTaskDataAccessInterface`, plus use-case packages: `login/`, `sync/`, `filter_sort/`, `local_tasks/`, `course_summary/` |
| **`adapters`** | `Controller` (stub) | `ViewManagerModel`, `ViewModel`, per-feature `*Controller`, `*Presenter`, `*ViewModel`, `*State` |
| **`framework`** | `CanvasDataAccess`, `LoginView`, `DesignSystemView`, `Theme` | `JsonConfigDataAccess`, `JsonLocalTaskDataAccess`, `DashboardView`, `TaskListPanel`, `TaskDetailPanel`, `AddTaskDialog`, `CourseSummaryPanel`, `SettingsPanel`, `AppBuilder` |
| **`src/test/java`** | *(none yet)* | JUnit 5 unit tests for every Interactor + `SortStrategy` (using in-memory fake DAOs) |

---

## 7. Team Roles, Git Workflow & Code Reviews

| Member | Role | MVP Focus |
| :--- | :--- | :--- |
| **Evan** | UI + Backend + Integrator | Foundation (`#01`), Login CA Reference (`#02`), Demo Wiring (`#11`), Weekend CA/SOLID Refactor (`#12`) |
| **Bernice** | Backend | Canvas API Sync & Fixes (`#03`), Course Summary Logic (`#04`) |
| **Attic** | Backend | Filter / Sort / Search & Strategy Pattern (`#05`), *(Stretch: Smart Priority `#13`)* |
| **Chris** | UI + Backend | Local Tasks & JSON Persistence (`#06`), Assignment Detail Pane & Add Task Dialog (`#09`) |
| **Ennia** | UI | Dashboard Shell & Sidebar (`#07`), Task List & Filter Bar (`#08`), Course Summary & Settings UI (`#10`) |

### Simple Git & PR Rules (for Full Teamwork Marks)
- **Never commit directly to `main`.** Create a branch per issue (e.g., `bernice/canvas-sync`, `attic/filter-sort`).
- **One PR per issue** — link the issue number in the PR description (`Closes #3`).
- **Every PR gets at least 1 teammate review** (leave at least 1–2 constructive comments checking naming, null-safety, or layer separation).
- **Never commit `../run/config.json` or `run/`** (already in `.gitignore` — double check `git status` before pushing!).

---

## 8. Issue Breakdown

All drafted GitHub issues live in [`docs/issues/`](./issues/README.md).
