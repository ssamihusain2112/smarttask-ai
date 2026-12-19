# SmartTask AI — AI-Powered Task Management and Productivity Platform

A full-stack web application that helps users manage tasks, track deadlines, break big goals into small steps using AI, create study plans, and monitor productivity from a dashboard.

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-6DB33F)
![React](https://img.shields.io/badge/React-18-61DAFB)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1)

## Features

- **Authentication:** registration, login, BCrypt password hashing, JWT-protected APIs
- **Task management:** create, view, edit, delete tasks; priority (Low/Medium/High), status (To do/In progress/Completed), category, start/due dates, estimated/actual duration
- **Search, filter, sort:** by title, status, priority, category; sort by due date, priority or creation date
- **AI task breakdown:** turn a goal such as "Prepare for my Java interview in 7 days" into actionable tasks; review before saving
- **AI study planner:** enter goal, hours per day, number of days and topics to get a day-wise plan; save it and track completion
- **Productivity dashboard:** total / pending / in-progress / completed / overdue tasks, completion %, due-soon list, recent tasks, 7-day activity chart (all from your own data)
- **Profile and settings:** update name and daily goal, change password
- **Responsive UI:** sidebar on desktop, bottom navigation on mobile, loading and empty states, toast messages, confirmation before delete
- **User isolation:** every user can access only their own tasks and study plans

## Tech Stack

| Layer | Technologies |
|---|---|
| Backend | Java 17+, Spring Boot 3.3.5, Spring Web, Spring Data JPA, Hibernate, Spring Security, JWT (jjwt), Bean Validation, Maven |
| Frontend | React 18, Vite, React Router, Axios, HTML5, CSS3 |
| Database | MySQL 8 |
| AI | Any OpenAI-compatible chat-completions API (configurable via environment variables) |
| Testing | JUnit 5, Spring Boot Test, MockMvc, H2 (in-memory, tests only) |

## Project Structure

```
SmartTask-AI/
├── backend/      Spring Boot REST API (controller, service, repository, entity, dto, security, ai, config, exception)
├── frontend/     React + Vite application (pages, components, layouts, services, context, utils)
├── database/     schema.sql, sample-data.sql
├── docs/         API, database and architecture documentation
├── .env.example  Environment variable template
└── README.md
```

## Getting Started

### Prerequisites
JDK 17 or 21, Maven 3.9+, Node.js 18+, MySQL 8 (+ MySQL Workbench).

### 1. Database
Run `database/schema.sql` in MySQL Workbench (optional demo data: `database/sample-data.sql`).

### 2. Backend (PowerShell)
```powershell
$env:DB_PASSWORD = "your-mysql-password"
$env:JWT_SECRET  = "a-random-string-of-at-least-32-characters"
$env:AI_API_KEY  = "your-ai-provider-key"     # optional, needed for real AI output
cd backend
mvn spring-boot:run
```
Backend runs at `http://localhost:8080`.

### 3. Frontend (new terminal)
```powershell
cd frontend
copy .env.example .env
npm install
npm run dev
```
Open `http://localhost:5173`, register an account and start adding tasks.

### Tests and build
```powershell
cd backend ; mvn test
cd frontend ; npm run build
```

## Environment Variables

| Variable | Purpose |
|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | MySQL connection |
| `JWT_SECRET` | JWT signing key (32+ characters) |
| `JWT_EXPIRATION_MINUTES` | Token lifetime (default 120) |
| `CORS_ORIGINS` | Allowed frontend origin (default `http://localhost:5173`) |
| `AI_API_KEY`, `AI_BASE_URL`, `AI_MODEL` | AI provider settings |
| `AI_FALLBACK_ENABLED` | `true` returns a clearly labelled offline template when no AI key is set (testing only) |

Never commit real passwords or API keys. The AI key stays on the backend and is never sent to the browser.

## API Overview

| Area | Endpoints |
|---|---|
| Auth | `POST /api/auth/register`, `POST /api/auth/login` |
| Tasks | `POST/GET /api/tasks`, `GET/PUT/DELETE /api/tasks/{id}`, `PATCH /api/tasks/{id}/status` |
| Dashboard | `GET /api/dashboard/summary`, `GET /api/dashboard/weekly-productivity` |
| AI | `POST /api/ai/breakdown`, `POST /api/ai/study-plan` |
| Study plans | `POST/GET /api/study-plans`, `GET/PUT/DELETE /api/study-plans/{id}` |
| Profile | `GET/PUT /api/users/me`, `PUT /api/users/me/password` |

Full details: [docs/API_DOCUMENTATION.md](docs/API_DOCUMENTATION.md)

## Security Notes

- Passwords are hashed with BCrypt; APIs are protected with signed, expiring JWTs
- Task and study-plan queries are always filtered by the logged-in user
- CORS is restricted to the configured frontend origin
- The JWT is stored in the browser's `localStorage` for simplicity (an XSS bug could expose it); logout is client-side only
- This is a learning/portfolio project and has not had a formal security review

## Limitations and Future Improvements

- No email or push notifications (only in-app due-soon and overdue indicators)
- No refresh tokens or rate limiting
- Frontend automated tests not yet added
- Possible additions: Docker setup, calendar view, task reminders, drag-and-drop board

## Author

**Sami Hussain** — Java Full Stack Developer
[GitHub](https://github.com/ssamihusain2112) · [LinkedIn](https://www.linkedin.com/in/sami-hussain-033208377/)
