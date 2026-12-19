-- SmartTask AI schema (MySQL 8.x). Run in MySQL Workbench, or let Hibernate create tables (DDL_AUTO=update).
CREATE DATABASE IF NOT EXISTS smarttask_ai CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE smarttask_ai;

CREATE TABLE IF NOT EXISTS users (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  name          VARCHAR(100) NOT NULL,
  email         VARCHAR(150) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  daily_goal    INT NOT NULL DEFAULT 3,
  created_at    DATETIME(6) NOT NULL,
  CONSTRAINT uq_users_email UNIQUE (email)
);

CREATE TABLE IF NOT EXISTS tasks (
  id                BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id           BIGINT NOT NULL,
  title             VARCHAR(200) NOT NULL,
  description       TEXT NULL,
  category          VARCHAR(60) NULL,
  priority          TINYINT NOT NULL,              -- 0=LOW, 1=MEDIUM, 2=HIGH
  status            VARCHAR(20) NOT NULL,          -- TODO | IN_PROGRESS | COMPLETED
  start_date        DATE NULL,
  due_date          DATE NOT NULL,
  estimated_minutes INT NULL,
  actual_minutes    INT NULL,
  completed_at      DATETIME(6) NULL,
  created_at        DATETIME(6) NOT NULL,
  updated_at        DATETIME(6) NOT NULL,
  CONSTRAINT fk_tasks_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_tasks_user_due (user_id, due_date),
  INDEX idx_tasks_user_status (user_id, status)
);

CREATE TABLE IF NOT EXISTS study_plans (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id       BIGINT NOT NULL,
  title         VARCHAR(200) NOT NULL,
  goal          TEXT NULL,
  hours_per_day DOUBLE NULL,
  days          INT NULL,
  created_at    DATETIME(6) NOT NULL,
  CONSTRAINT fk_plans_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_plans_user (user_id)
);

CREATE TABLE IF NOT EXISTS study_plan_items (
  id               BIGINT AUTO_INCREMENT PRIMARY KEY,
  plan_id          BIGINT NOT NULL,
  day_number       INT NOT NULL,
  title            VARCHAR(200) NOT NULL,
  description      TEXT NULL,
  duration_minutes INT NULL,
  priority         TINYINT NOT NULL,
  completed        BIT(1) NOT NULL DEFAULT b'0',
  CONSTRAINT fk_items_plan FOREIGN KEY (plan_id) REFERENCES study_plans(id) ON DELETE CASCADE
);
