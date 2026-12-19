# Implementation & Verification Report

## Actually executed in the build environment
- `npm install` and `npm run build` for the React frontend: **succeeded** (104 modules, production bundle produced).

## NOT executed (be aware before relying on it)
- **Backend compilation: not done.** The build environment had JDK 21 but no Maven and no access to Maven Central, so the Spring Boot dependencies could not be downloaded. The Java code was written carefully but has **never been compiled**; expect that you may hit small compile errors on first `mvn test` (typos, import issues) that need fixing.
- **Backend tests: written but never run** (`SmartTaskApiTest` – 6 integration tests on H2: register/login/duplicate, 401 without token, task CRUD + validation, cross-user isolation, dashboard counts, study-plan persistence/ownership, AI-without-key 503; `AiServiceParseTest` – 2 unit tests). No pass/fail result exists.
- MySQL connection, SQL scripts, real AI provider calls, JWT expiry, and the UI against a live backend: **untested**.
- Frontend automated tests: **not included** (no test runner configured).

## Implemented (by code, unverified at runtime)
Auth (BCrypt, JWT), task CRUD with search/filter/sort, status PATCH, dashboard summary and weekly data from real DB queries, AI breakdown and study planner via configurable OpenAI-compatible API (503 setup message when no key; clearly labelled offline template only if `AI_FALLBACK_ENABLED=true`), saved study plans with item completion, profile/password, responsive React UI with loading/empty states, toasts and delete confirmation.

## Known limitations
- No email/push notifications (deadline and overdue indicators in the UI only).
- JWT kept in localStorage; logout is client-side only; no refresh tokens, rate limiting or formal security review.
- AI output quality/format depends on the provider; unusable output returns an error rather than fake data.
- Dashboard "weekly" chart counts tasks by `created_at`/`completed_at` of the last 7 days.
- Maven wrapper not included; install Maven separately.
