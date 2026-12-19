package com.smarttask.dto;

import com.smarttask.entity.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

/** All request/response shapes. JPA entities are never returned directly. */
public final class Dtos {
    private Dtos() {}

    // ----- auth / user -----
    public record RegisterReq(@NotBlank @Size(max = 100) String name,
                              @NotBlank @Email @Size(max = 150) String email,
                              @NotBlank @Size(min = 8, max = 72, message = "must be 8-72 characters") String password) {}
    public record LoginReq(@NotBlank String email, @NotBlank String password) {}
    public record UserRes(Long id, String name, String email, int dailyGoal) {
        public static UserRes from(User u) { return new UserRes(u.id, u.name, u.email, u.dailyGoal); }
    }
    public record AuthRes(String token, UserRes user) {}
    public record ProfileReq(@NotBlank @Size(max = 100) String name, @NotNull @Min(1) @Max(50) Integer dailyGoal) {}
    public record PasswordReq(@NotBlank String currentPassword,
                              @NotBlank @Size(min = 8, max = 72, message = "must be 8-72 characters") String newPassword) {}

    // ----- tasks -----
    public record TaskReq(@NotBlank @Size(max = 200) String title,
                          @Size(max = 5000) String description,
                          @Size(max = 60) String category,
                          @NotNull Priority priority,
                          Status status,
                          LocalDate startDate,
                          @NotNull LocalDate dueDate,
                          @Min(0) Integer estimatedMinutes,
                          @Min(0) Integer actualMinutes) {}
    public record StatusReq(@NotNull Status status) {}
    public record TaskRes(Long id, String title, String description, String category, Priority priority, Status status,
                          LocalDate startDate, LocalDate dueDate, Integer estimatedMinutes, Integer actualMinutes,
                          LocalDateTime completedAt, LocalDateTime createdAt, LocalDateTime updatedAt, boolean overdue) {
        public static TaskRes from(Task t) {
            boolean overdue = t.status != Status.COMPLETED && t.dueDate.isBefore(LocalDate.now());
            return new TaskRes(t.id, t.title, t.description, t.category, t.priority, t.status, t.startDate, t.dueDate,
                    t.estimatedMinutes, t.actualMinutes, t.completedAt, t.createdAt, t.updatedAt, overdue);
        }
    }

    // ----- study plans -----
    public record PlanItemReq(@NotNull @Min(1) Integer dayNumber, @NotBlank @Size(max = 200) String title,
                              @Size(max = 5000) String description, @Min(0) Integer durationMinutes,
                              @NotNull Priority priority, boolean completed) {}
    public record PlanReq(@NotBlank @Size(max = 200) String title, @Size(max = 5000) String goal,
                          @DecimalMin("0.0") Double hoursPerDay, @Min(1) Integer days,
                          @NotEmpty @Valid List<@Valid PlanItemReq> items) {}
    public record PlanItemRes(Long id, int dayNumber, String title, String description, Integer durationMinutes,
                              Priority priority, boolean completed) {}
    public record PlanRes(Long id, String title, String goal, Double hoursPerDay, Integer days, LocalDateTime createdAt,
                          List<PlanItemRes> items) {}

    // ----- AI -----
    public record BreakdownReq(@NotBlank @Size(max = 1000) String goal) {}
    public record StudyPlanAiReq(@NotBlank @Size(max = 1000) String goal,
                                 @NotNull @DecimalMin("0.5") @DecimalMax("16") Double hoursPerDay,
                                 @NotNull @Min(1) @Max(60) Integer days,
                                 @Size(max = 1000) String topics, @Size(max = 300) String schedule) {}
    public record AiItem(int dayNumber, String title, String description, int durationMinutes, Priority priority) {}
    /** source is "AI" for a real provider answer or "LOCAL_TEMPLATE" for the clearly-labelled offline fallback. */
    public record AiPlanRes(String source, String summary, List<AiItem> items) {}

    // ----- dashboard -----
    public record SummaryRes(long total, long pending, long inProgress, long completed, long overdue,
                             double completionPercentage, List<TaskRes> upcoming, List<TaskRes> recent) {}
    public record DayStat(LocalDate date, long created, long completed) {}

    // ----- errors -----
    public record ErrorRes(Instant timestamp, int status, String message, Map<String, String> details) {
        public ErrorRes(int status, String message, Map<String, String> details) { this(Instant.now(), status, message, details); }
    }
}
