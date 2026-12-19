package com.smarttask.controller;

import com.smarttask.dto.Dtos.*;
import com.smarttask.entity.*;
import com.smarttask.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskService service;
    public TaskController(TaskService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<TaskRes> create(@AuthenticationPrincipal Long uid, @Valid @RequestBody TaskReq r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(uid, r));
    }

    @GetMapping
    public List<TaskRes> list(@AuthenticationPrincipal Long uid, @RequestParam(required = false) String q,
                              @RequestParam(required = false) Status status, @RequestParam(required = false) Priority priority,
                              @RequestParam(required = false) String category, @RequestParam(required = false) String sortBy,
                              @RequestParam(required = false) String direction) {
        return service.list(uid, q, status, priority, category, sortBy, direction);
    }

    @GetMapping("/{id}")
    public TaskRes get(@AuthenticationPrincipal Long uid, @PathVariable Long id) { return service.get(uid, id); }

    @PutMapping("/{id}")
    public TaskRes update(@AuthenticationPrincipal Long uid, @PathVariable Long id, @Valid @RequestBody TaskReq r) { return service.update(uid, id, r); }

    @PatchMapping("/{id}/status")
    public TaskRes status(@AuthenticationPrincipal Long uid, @PathVariable Long id, @Valid @RequestBody StatusReq r) { return service.changeStatus(uid, id, r.status()); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Long uid, @PathVariable Long id) { service.delete(uid, id); }
}
