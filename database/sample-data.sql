-- OPTIONAL demo data. Demo login: demo@smarttask.local / Demo@12345  (BCrypt hash below; change or delete for real use)
USE smarttask_ai;
INSERT INTO users (name, email, password_hash, daily_goal, created_at)
VALUES ('Demo User', 'demo@smarttask.local', '$2a$10$oQA2LZvmduHzmYcJUFcRVufvaF45pTyGMX3o44.JLViq/.tNLWxg2', 3, NOW(6));
SET @uid = LAST_INSERT_ID();
INSERT INTO tasks (user_id, title, description, category, priority, status, due_date, estimated_minutes, completed_at, created_at, updated_at) VALUES
 (@uid, 'Revise Java Collections', 'List, Set, Map internals', 'Study', 2, 'IN_PROGRESS', CURDATE() + INTERVAL 1 DAY, 90, NULL, NOW(6), NOW(6)),
 (@uid, 'Build REST API practice project', 'CRUD with Spring Boot', 'Study', 1, 'TODO', CURDATE() + INTERVAL 3 DAY, 180, NULL, NOW(6), NOW(6)),
 (@uid, 'Submit assignment', NULL, 'College', 2, 'TODO', CURDATE() - INTERVAL 1 DAY, 60, NULL, NOW(6), NOW(6)),
 (@uid, 'Set up MySQL', 'Install and create schema', 'Setup', 0, 'COMPLETED', CURDATE(), 30, NOW(6), NOW(6), NOW(6));
