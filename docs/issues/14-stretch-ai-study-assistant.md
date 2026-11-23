# Issue 14: Stretch — AI Study Assistant (OpenAI / Claude / Gemini)

- **Assignee:** Evan
- **Labels:** `stretch`, `backend`, `ui`, `design-pattern`
- **User Story:** US-S2 — *As a student, I want an AI assistant to break an assignment into study subtasks and estimate effort.*
- **Target:** Stretch (after Fri Dec 4 MVP Demo)

## Goal
Integrate an LLM API behind a clean **Adapter + Strategy** interface so Canopy can break any Canvas assignment into actionable study subtasks (and save them as `CustomTask` items!).

## Tasks
- [ ] Define `LlmServiceInterface` in `usecase/ai_breakdown/`:
  - `List<String> suggestSubtasks(Assignment assignment)` (or structured result with effort estimate + steps).
- [ ] Implement at least one provider adapter in `framework/llm/` (e.g., `OpenAiLlmAdapter`, `ClaudeLlmAdapter`, or `GeminiLlmAdapter` using `OkHttp` + `Gson`), with provider selection + API key stored in `Configuration` / `SettingsPanel`.
- [ ] Create `GenerateBreakdownInteractor` + unit tests using a fake `LlmServiceInterface`.
- [ ] Add an `"AI Break Down"` button in `TaskDetailPanel` that displays suggested subtasks and lets the user click `"Add as Custom Tasks"`.

## Acceptance Criteria
- Works cleanly with a real API key, and fails gracefully (friendly message) when no AI API key is configured.
- Swapping between OpenAI, Claude, and Gemini requires zero changes to `usecase/` (Dependency Inversion & Strategy pattern!).
