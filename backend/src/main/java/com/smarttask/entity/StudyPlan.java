package com.smarttask.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "study_plans", indexes = @Index(name = "idx_plans_user", columnList = "user_id"))
public class StudyPlan {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    public User user;
    @Column(nullable = false, length = 200)
    public String title;
    @Column(columnDefinition = "TEXT")
    public String goal;
    public Double hoursPerDay;
    public Integer days;
    @Column(nullable = false, updatable = false)
    public LocalDateTime createdAt = LocalDateTime.now();
    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dayNumber ASC, id ASC")
    public List<StudyPlanItem> items = new ArrayList<>();
}
