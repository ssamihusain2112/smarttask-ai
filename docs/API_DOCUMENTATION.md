# API Documentation
Base URL `http://localhost:8080`. JSON everywhere. Except `/api/auth/*`, send `Authorization: Bearer <token>`.
Errors: `{ "timestamp", "status", "message", "details": { field: message } }` (400 validation, 401, 404, 409, 503 AI unavailable).

| Method & path | Body / params | Success |
|---|---|---|
| POST /api/auth/register | `{name,email,password(8-72)}` | 201 `{token,user}`; 409 duplicate email |
| POST /api/auth/login | `{email,password}` | 200 `{token,user}`; 401 |
| POST /api/tasks | `{title*,description,category,priority* LOW/MEDIUM/HIGH,status,startDate,dueDate*,estimatedMinutes,actualMinutes}` | 201 task |
| GET /api/tasks | `q,status,priority,category,sortBy(dueDate/priority/createdAt),direction(asc/desc)` | 200 list |
| GET /api/tasks/{id} | | 200 / 404 |
| PUT /api/tasks/{id} | same as create | 200 |
| PATCH /api/tasks/{id}/status | `{status: TODO/IN_PROGRESS/COMPLETED}` | 200 |
| DELETE /api/tasks/{id} | | 204 |
| GET /api/dashboard/summary | | `{total,pending,inProgress,completed,overdue,completionPercentage,upcoming[],recent[]}` |
| GET /api/dashboard/weekly-productivity | | 7 × `{date,created,completed}` |
| POST /api/ai/breakdown | `{goal}` | `{source: AI\|LOCAL_TEMPLATE, summary, items[{dayNumber,title,description,durationMinutes,priority}]}`; 503 if not configured |
| POST /api/ai/study-plan | `{goal,hoursPerDay,days,topics,schedule}` | same shape as breakdown |
| POST/GET /api/study-plans, GET/PUT/DELETE /api/study-plans/{id} | `{title*,goal,hoursPerDay,days,items*[{dayNumber,title,description,durationMinutes,priority,completed}]}` | plan with items |
| GET /api/users/me | | user |
| PUT /api/users/me | `{name,dailyGoal 1-50}` | user |
| PUT /api/users/me/password | `{currentPassword,newPassword}` | 204; 400 if current is wrong |
