# SmartTask AI — AI-Powered Task Management and Productivity Platform

Spring Boot 3.3.5 (Java 17+) + MySQL 8 + React 18 (Vite 5). Versions are pinned in `backend/pom.xml` and `frontend/package.json`.

> **Status:** see [docs/VERIFICATION_REPORT.md](docs/VERIFICATION_REPORT.md) for exactly what was and was not verified.

## 1. Prerequisites
| Tool | Version | Check |
|---|---|---|
| JDK | 17 or 21 | `java -version` |
| Maven | 3.9+ | `mvn -v` |
| Node.js + npm | 18+ (20/22 fine) | `node -v` ; `npm -v` |
| MySQL Server + Workbench | 8.x | open Workbench |

Install: JDK from adoptium.net (tick "Set JAVA_HOME"); Maven: unzip from maven.apache.org, add its `bin` folder to PATH (or `winget install Apache.Maven`); Node from nodejs.org (LTS).

## 2. Create the database (MySQL Workbench)
1. Open Workbench, connect to your local server.
2. File → Open SQL Script → `database/schema.sql` → click the lightning bolt (Execute).
3. Optional demo data: run `database/sample-data.sql` (login `demo@smarttask.local` / `Demo@12345`).
(Alternatively just create the empty schema `CREATE DATABASE smarttask_ai;` and Hibernate creates the tables on first start.)

## 3. Configure environment variables (PowerShell, backend window)
Run from any folder, in the **same PowerShell window** you start the backend from:
```powershell
$env:DB_PASSWORD = "your-mysql-password"
$env:DB_USERNAME = "root"
$env:JWT_SECRET  = "put-a-random-string-of-32-or-more-characters-here"
# AI (optional but needed for real AI output):
$env:AI_API_KEY  = "your-provider-key"
# $env:AI_BASE_URL = "https://api.openai.com/v1"   # any OpenAI-compatible endpoint
# $env:AI_MODEL    = "gpt-4o-mini"
```
Without `AI_API_KEY` the AI pages show: "AI is not configured..." For UI testing only, `$env:AI_FALLBACK_ENABLED = "true"` returns a template clearly labelled **not AI-generated**.

## 4. Run the backend
```powershell
cd SmartTask-AI\backend
mvn spring-boot:run
```
API runs at http://localhost:8080.

## 5. Run the frontend (second PowerShell window)
```powershell
cd SmartTask-AI\frontend
copy .env.example .env
npm install
npm run dev
```
Open http://localhost:5173.

## 6. Try each feature
1. **Register** → you are logged in. **Log out / Log in** via sidebar.
2. **Tasks** → New task, edit, change status, search/filter/sort, delete (asks to confirm).
3. **AI Breakdown** → enter a goal, review, untick items, "Save selected as tasks".
4. **Study Planner** → goal, hours/day, days, topics → generate → save → **My Plans** (tick items to track completion, rename, delete).
5. **Dashboard** → counts, completion %, due-soon list, 7-day chart (all from your data).
6. **Profile** → change name/daily goal/password.

## 7. Tests and build
```powershell
cd SmartTask-AI\backend ; mvn test          # uses in-memory H2, no MySQL needed
cd SmartTask-AI\frontend ; npm run build
```

## 8. Troubleshooting
| Problem | Fix |
|---|---|
| `Could not resolve placeholder 'DB_PASSWORD'` / `JWT_SECRET` | Set the env vars in the same window you run `mvn` from. |
| `JWT_SECRET must be set and at least 32 characters` | Use a longer secret. |
| `Access denied for user 'root'` | Wrong `DB_USERNAME`/`DB_PASSWORD`. |
| `Unknown database 'smarttask_ai'` | Run `schema.sql` or `CREATE DATABASE smarttask_ai;`. |
| Browser shows CORS error | Frontend origin must match `CORS_ORIGINS` (default `http://localhost:5173`). |
| "Cannot reach the server" in UI | Backend not running, or wrong `VITE_API_BASE_URL` in `frontend/.env`. |
| AI returns 503 | Missing/invalid `AI_API_KEY`, wrong `AI_BASE_URL`/`AI_MODEL`, or provider quota. |
| Port 8080 busy | `$env:PORT = "8081"` and update `VITE_API_BASE_URL`. |

## 9. Security notes
- Passwords: BCrypt. JWT: HS256, signed with `JWT_SECRET`, expires after `JWT_EXPIRATION_MINUTES` (default 120).
- **Token storage:** the frontend keeps the JWT in `localStorage` for simplicity. Trade-off: any XSS bug could read it; an httpOnly cookie avoids that but needs CSRF protection. React escapes output by default, but this app has had no formal security review — do not treat it as production-ready.
- Logout is client-side (stateless JWT); a stolen token stays valid until it expires.
- Every task/plan query is filtered by the logged-in user id; other users' records return 404.
- The AI key lives only in the backend environment.
