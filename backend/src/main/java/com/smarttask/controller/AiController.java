package com.smarttask.controller;

import com.smarttask.ai.AiService;
import com.smarttask.dto.Dtos.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiController {
    private final AiService ai;
    public AiController(AiService ai) { this.ai = ai; }

    @PostMapping("/breakdown")
    public AiPlanRes breakdown(@Valid @RequestBody BreakdownReq r) { return ai.breakdown(r.goal()); }

    @PostMapping("/study-plan")
    public AiPlanRes studyPlan(@Valid @RequestBody StudyPlanAiReq r) { return ai.studyPlan(r); }
}
