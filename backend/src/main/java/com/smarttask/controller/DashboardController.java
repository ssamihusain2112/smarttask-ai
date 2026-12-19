package com.smarttask.controller;

import com.smarttask.dto.Dtos.*;
import com.smarttask.service.DashboardService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final DashboardService service;
    public DashboardController(DashboardService service) { this.service = service; }

    @GetMapping("/summary")
    public SummaryRes summary(@AuthenticationPrincipal Long uid) { return service.summary(uid); }

    @GetMapping("/weekly-productivity")
    public List<DayStat> weekly(@AuthenticationPrincipal Long uid) { return service.weekly(uid); }
}
