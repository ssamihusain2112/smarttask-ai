# Database Design
```
users 1──* tasks
users 1──* study_plans 1──* study_plan_items
```
- `users.email` UNIQUE. All child tables have `user_id` / `plan_id` foreign keys with ON DELETE CASCADE.
- Indexes: `tasks(user_id, due_date)`, `tasks(user_id, status)`, `study_plans(user_id)`.
- `priority` is stored as a number (LOW=0, MEDIUM=1, HIGH=2) so sorting by priority works; `status` is stored as text.
- Overdue is derived (`due_date < today AND status <> COMPLETED`), not stored. `completed_at` powers the weekly chart.
- Full DDL: `database/schema.sql`.
