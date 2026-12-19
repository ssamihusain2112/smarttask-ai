# Architecture
Backend packages (`com.smarttask`): `controller` (HTTP only) → `service` (business rules, ownership checks) → `repository` (Spring Data JPA) → `entity`. `dto` (Dtos.java records) is the API contract, `security` (JWT filter/service), `config` (Spring Security, CORS), `exception` (typed exceptions + global handler), `ai` (provider client).

Request flow: React → Axios (adds Bearer token) → JwtAuthFilter (principal = user id) → controller → service (every query filtered by user id) → MySQL.

AI: `AiService` calls an OpenAI-compatible `/chat/completions` endpoint, asks for strict JSON, sanitises the result (priority/duration/day clamped) and returns it for the user to review; nothing is saved until the user confirms. No key → 503 with a setup message (or a labelled `LOCAL_TEMPLATE` when `AI_FALLBACK_ENABLED=true`).

Frontend (`src`): `pages`, `components`, `layouts` (sidebar/mobile bottom nav), `services/api.js` (central Axios + 401 handling), `context` (auth, toasts), `utils`.
