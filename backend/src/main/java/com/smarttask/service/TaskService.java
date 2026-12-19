package com.smarttask.service;

import com.smarttask.dto.Dtos.*;
import com.smarttask.entity.*;
import com.smarttask.exception.ApiExceptions.*;
import com.smarttask.repository.*;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

/** Every method takes the logged-in user's id and only touches that user's rows. */
@Service
public class TaskService {
    private final TaskRepository tasks;
    private final UserRepository users;
    public TaskService(TaskRepository tasks, UserRepository users) { this.tasks = tasks; this.users = users; }

    @Transactional(readOnly = true)
    public List<TaskRes> list(Long uid, String q, Status status, Priority priority, String category, String sortBy, String dir) {
        Sort.Direction d = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        String prop = switch (sortBy == null ? "" : sortBy) {   // whitelist, never trust raw sort input
            case "priority" -> "priority";
            case "createdAt" -> "createdAt";
            default -> "dueDate";
        };
        return tasks.search(uid, q == null ? "" : q.trim(), status, priority, category == null ? "" : category.trim(),
                Sort.by(d, prop).and(Sort.by("id"))).stream().map(TaskRes::from).toList();
    }

    @Transactional(readOnly = true)
    public TaskRes get(Long uid, Long id) { return TaskRes.from(owned(uid, id)); }

    @Transactional
    public TaskRes create(Long uid, TaskReq r) {
        Task t = new Task();
        t.user = users.getReferenceById(uid);
        apply(t, r);
        return TaskRes.from(tasks.save(t));
    }

    @Transactional
    public TaskRes update(Long uid, Long id, TaskReq r) {
        Task t = owned(uid, id);
        apply(t, r);
        return TaskRes.from(tasks.save(t));
    }

    @Transactional
    public TaskRes changeStatus(Long uid, Long id, Status status) {
        Task t = owned(uid, id);
        setStatus(t, status);
        return TaskRes.from(tasks.save(t));
    }

    @Transactional
    public void delete(Long uid, Long id) { tasks.delete(owned(uid, id)); }

    /** Ownership check: someone else's task looks exactly like a missing task (404). */
    private Task owned(Long uid, Long id) {
        return tasks.findByIdAndUserId(id, uid).orElseThrow(() -> new NotFoundException("Task not found"));
    }

    private void apply(Task t, TaskReq r) {
        if (r.startDate() != null && r.startDate().isAfter(r.dueDate()))
            throw new BadRequestException("Start date must be on or before the due date");
        t.title = r.title().trim();
        t.description = r.description();
        t.category = r.category() == null || r.category().isBlank() ? null : r.category().trim();
        t.priority = r.priority();
        t.startDate = r.startDate();
        t.dueDate = r.dueDate();
        t.estimatedMinutes = r.estimatedMinutes();
        t.actualMinutes = r.actualMinutes();
        setStatus(t, r.status() == null ? Status.TODO : r.status());
    }

    private void setStatus(Task t, Status s) {
        if (s == Status.COMPLETED && t.status != Status.COMPLETED) t.completedAt = LocalDateTime.now();
        if (s != Status.COMPLETED) t.completedAt = null;
        t.status = s;
    }
}
