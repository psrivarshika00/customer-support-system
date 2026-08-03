# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

An email-based customer support ticketing system for a single business (single admin, no customer accounts/portal). Customer emails become tickets; AI auto-categorizes and, when confident, auto-responds using a document-based knowledge base; low-confidence cases escalate to the admin, who works everything through a dashboard. See `PROJECT_PLAN.md` for full product scope (ticket statuses, MVP feature list, explicit out-of-scope items) and `tech-stack.md` for the stack rationale.

## Repo layout

- `backend/` — Spring Boot (Java 21, Maven) API
- `frontend/` — React + Vite admin dashboard
- No monorepo tooling ties them together; run/build each independently.

## Backend (`backend/`)

Spring Boot 4.1.0, Maven, package root `com.customersupport.backend`.

**Commands** (run from `backend/`):
- `./mvnw compile` — compile only
- `./mvnw spring-boot:run` — run the dev server (port 8080)
- `./mvnw test` — run all tests; `./mvnw test -Dtest=ClassName#methodName` for a single test
- `./mvnw -q compile` for quiet output when just checking compilation

**Stack specifics:**
- **Spring AI** (`spring-ai-bom` 2.0.0) — Google Gemini for chat (`spring-ai-starter-model-google-genai`, Gemini Developer API key flow, model `gemini-2.5-flash`), local ONNX embeddings via `spring-ai-starter-model-transformers` (no external embedding API key needed; the model auto-downloads to a temp cache on first run and takes ~40s), and `spring-ai-tika-document-reader` for parsing uploaded PDF/Word knowledge-base documents.
- **Database**: MySQL, local instance, JDBC URL includes `createDatabaseIfNotExist=true` so the schema is created automatically. `spring.jpa.hibernate.ddl-auto=update`.
- **Security**: `spring-boot-starter-security` with a custom `SecurityConfig` (`config/SecurityConfig.java`) — no more Spring Boot auto-config placeholder password. Admin credentials are stored in the database (`admins` table, `auth/Admin.java` entity) with the password hashed via `BCryptPasswordEncoder` (never stored/logged in plaintext). `AdminSeeder` (`CommandLineRunner`) seeds a single admin row on first startup from `app.admin.username`/`app.admin.password` (env-overridable via `ADMIN_USERNAME`/`ADMIN_PASSWORD`, default `admin`/`admin123` for local dev) — it only seeds when the `admins` table is empty, so changing these env vars after the first run has no effect until the row is manually updated/deleted. Auth flow is session-based, not basic auth: `POST /api/auth/login` (`auth/AuthController.java`) authenticates via `AuthenticationManager`/`DaoAuthenticationProvider` (`AdminUserDetailsService` loads the `Admin` row) and persists the result into an `HttpSession` through `SecurityContextRepository`; `GET /api/auth/me` and `POST /api/auth/logout` read/clear that session. Only `/api/health` and `/api/auth/login` are `permitAll()`; every other endpoint requires an authenticated session. This is still a single-admin model (see PROJECT_PLAN.md "Security & Auth") — no multi-user roles, password reset flow, or account lockout yet.
- **Config** lives in `src/main/resources/application.yml` (not `.properties` — the generated default was replaced). Key externalized values: `DB_USERNAME`/`DB_PASSWORD` (default `root`/`password` for the local dev MySQL instance) and `GEMINI_API_KEY` (empty by default — must be set in the environment for any AI-calling code to work).
- Server runs on port 8080.

**Generating/regenerating parts of the project via start.spring.io**: if you fetch a new `pom.xml`/project from `https://start.spring.io`, note that its `bootVersion` metadata uses legacy-style ids like `4.1.0.RELEASE` — passing that literal string as the `bootVersion` query param produces a parent POM version that does **not** exist on Maven Central. Strip the `.RELEASE`/`.BUILD-SNAPSHOT` suffix (e.g. use `4.1.0`, not `4.1.0.RELEASE`) when calling the API directly.

## Frontend (`frontend/`)

React 19 + Vite, **plain JavaScript** (JSX), not TypeScript — the project was bootstrapped from Vite's `react-ts` template and later fully converted to JS, so there is no `tsc` build step, no `tsconfig*.json`, and no `@types/*` packages. Don't reintroduce TypeScript tooling assumptions (e.g. the checked-in `frontend/README.md` is stale boilerplate from the original TS template and describes options that no longer apply).

**Commands** (run from `frontend/`):
- `npm run dev` — dev server on port 5173
- `npm run build` — production build (just `vite build`, no type-check step)
- `npm run lint` — oxlint (config in `.oxlintrc.json`; plugins are `react` and `oxc` only — no `typescript` plugin)
- `npm run preview` — preview a production build
- `npm run test` — run Vitest unit tests once; `npm run test:watch` for watch mode
- `npm run test:e2e` — run Playwright e2e tests (see Testing section below)

**Stack specifics:**
- Styling is Tailwind CSS v4 via the `@tailwindcss/vite` plugin — there is no `tailwind.config.js`/PostCSS setup; Tailwind is enabled by the Vite plugin plus a single `@import "tailwindcss";` in `src/index.css`.
- `vite.config.js` proxies `/api/*` to `http://localhost:8080` so frontend code can call the backend with relative paths (e.g. `fetch('/api/health')`) during dev without CORS issues.

## Testing

**Backend** (`backend/src/test/java/...`), run via `./mvnw test`:
- Unit tests (e.g. `AdminUserDetailsServiceTest`, `AdminSeederTest`, `AuthControllerTest`) use plain Mockito — no Spring context, no DB.
- Integration tests (e.g. `AuthControllerIntegrationTest`) use `@WebMvcTest` with the real `SecurityConfig`, `AuthController`, `AdminUserDetailsService`, and `BCryptPasswordEncoder` wired together through MockMvc. Only `AdminRepository` is mocked (`@MockitoBean`) — there is no test database (no H2, no test MySQL schema); the repository boundary is the mock seam. Follow this pattern for new integration tests rather than standing up a real DB.

**Frontend** (`frontend/src/`), run via `npm run test`:
- Vitest + `@testing-library/react`, jsdom environment, config lives in the `test` block of `vite.config.js`. Setup file `src/test/setup.js` registers `@testing-library/jest-dom` matchers and an `afterEach(cleanup)` (needed because `test.globals` is off, so testing-library's auto-cleanup doesn't self-register).
- Test files live next to the code as `*.test.js`/`*.test.jsx` (e.g. `api/auth.test.js`, `components/ProtectedRoute.test.jsx`, `context/AuthContext.test.jsx`). `../api/axios` is mocked with `vi.mock` so these don't hit the network.

**E2E** (`frontend/e2e/*.spec.js`), run via `npm run test:e2e` (Playwright, config in `frontend/playwright.config.js`):
- `playwright.config.js` only manages the frontend dev server (`npm run dev` on port 5173, `reuseExistingServer: true`). It does **not** start the backend or MySQL — both must already be running (see "Running both together" below) before the e2e suite is run.
- Tests log in with the seeded admin credentials, defaulting to `admin`/`admin123` (the `app.admin.username`/`app.admin.password` defaults in `application.yml`). If you've overridden `ADMIN_USERNAME`/`ADMIN_PASSWORD` for your local backend, pass matching `E2E_ADMIN_USERNAME`/`E2E_ADMIN_PASSWORD` env vars to the test run.
- Only Chromium is installed (`npx playwright install chromium`) — add other browsers only if a real cross-browser bug shows up.

## Running both together

Backend and frontend are started independently (`./mvnw spring-boot:run` in `backend/`, `npm run dev` in `frontend/`). MySQL must already be running locally before the backend starts — JPA/Hibernate will fail fast with an auth or connection error otherwise. There is no Docker Compose or other orchestration set up.
