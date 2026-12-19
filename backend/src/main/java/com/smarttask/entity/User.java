package com.smarttask.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false, length = 100)
    public String name;
    @Column(nullable = false, unique = true, length = 150)
    public String email;
    @Column(nullable = false)
    public String passwordHash;
    /** Preference: how many tasks the user wants to finish per day. */
    public int dailyGoal = 3;
    @Column(nullable = false, updatable = false)
    public LocalDateTime createdAt = LocalDateTime.now();
}
