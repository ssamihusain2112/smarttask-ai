package com.smarttask.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "tasks", indexes = {
        @Index(name = "idx_tasks_user_due", columnList = "user_id, dueDate"),
        @Index(name = "idx_tasks_user_status", columnList = "user_id, status")})
public class Task {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    public User user;
    @Column(nullable = false, length = 200)
    public String title;
    @Column(columnDefinition = "TEXT")
    public String description;
    @Column(length = 60)
    public String category;
    @Enumerated(EnumType.ORDINAL)
    @Column(nullable = false)
    public Priority priority = Priority.MEDIUM;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public Status status = Status.TODO;
    public LocalDate startDate;
    @Column(nullable = false)
    public LocalDate dueDate;
    public Integer estimatedMinutes;
    public Integer actualMinutes;
    public LocalDateTime completedAt;
    @Column(nullable = false, updatable = false)
    public LocalDateTime createdAt;
    @Column(nullable = false)
    public LocalDateTime updatedAt;

    @PrePersist void onCreate() { createdAt = LocalDateTime.now(); updatedAt = createdAt; }
    @PreUpdate void onUpdate() { updatedAt = LocalDateTime.now(); }
}
