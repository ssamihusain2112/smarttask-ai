package com.smarttask.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "study_plan_items")
public class StudyPlanItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    public StudyPlan plan;
    @Column(nullable = false)
    public int dayNumber;
    @Column(nullable = false, length = 200)
    public String title;
    @Column(columnDefinition = "TEXT")
    public String description;
    public Integer durationMinutes;
    @Enumerated(EnumType.ORDINAL)
    @Column(nullable = false)
    public Priority priority = Priority.MEDIUM;
    @Column(nullable = false)
    public boolean completed;
}
