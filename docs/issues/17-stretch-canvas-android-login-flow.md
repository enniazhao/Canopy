# Issue 17: Stretch — Research & Prototype Canvas Android Login Flow

- **Assignee:** Evan
- **Labels:** `stretch`, `research`, `backend`, `ui`
- **User Story:** US-S5 — *As a student, I want to log into Canvas seamlessly (without manually generating an API token) by adapting the Canvas Android app's login flow.*
- **Target:** Stretch (after Fri Dec 4 MVP Demo)

## Goal
Pore over the open-source Canvas Android app (`instructure/canvas-android`) to understand how its native login/authentication flow works, document the findings, and prototype a desktop-friendly version in Canopy (while keeping manual API token login as a fallback).

## Tasks
- [ ] Inspect the Canvas Android app's authentication flow (e.g., school/domain lookup, `mobile_verify`, SSO/WebView login, OAuth2 token exchange, token refresh, and/or QR code login).
- [ ] Document the exact HTTP requests, redirects, parameters, and constraints (including how it interacts with institutional SSO like UofT Quercus / Shibboleth) in a short note under `docs/`.
- [ ] Evaluate feasibility for a Java Swing desktop app (e.g., system browser + localhost callback, WebView, or QR/token flow) and note any limitations or security trade-offs.
- [ ] If feasible, put authentication behind a clean interface (`AuthStrategy` / `CanvasAuthServiceInterface` in `usecase/login/`) and add a prototype login option on `LoginView` alongside the manual API token flow.

## Acceptance Criteria
- Clear written summary of how the Canvas Android app's login flow works and whether it can be cleanly supported in Canopy.
- Existing manual Canvas URL + API token login continues to work untouched as the reliable default/fallback.
- If implemented, any new login flow follows Clean Architecture (auth mechanics stay in `framework/`, behind a `usecase/` interface).
