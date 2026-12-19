package com.smarttask.controller;

import com.smarttask.dto.Dtos.*;
import com.smarttask.service.StudyPlanService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/study-plans")
public class StudyPlanController {
    private final StudyPlanService service;
    public StudyPlanController(StudyPlanService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<PlanRes> create(@AuthenticationPrincipal Long uid, @Valid @RequestBody PlanReq r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(uid, r));
    }
    @GetMapping
    public List<PlanRes> list(@AuthenticationPrincipal Long uid) { return service.list(uid); }
    @GetMapping("/{id}")
    public PlanRes get(@AuthenticationPrincipal Long uid, @PathVariable Long id) { return service.get(uid, id); }
    @PutMapping("/{id}")
    public PlanRes update(@AuthenticationPrincipal Long uid, @PathVariable Long id, @Valid @RequestBody PlanReq r) { return service.update(uid, id, r); }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Long uid, @PathVariable Long id) { service.delete(uid, id); }
}
