package com.smarttask.service;

import com.smarttask.dto.Dtos.*;
import com.smarttask.entity.*;
import com.smarttask.exception.ApiExceptions.NotFoundException;
import com.smarttask.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class StudyPlanService {
    private final StudyPlanRepository plans;
    private final UserRepository users;
    public StudyPlanService(StudyPlanRepository plans, UserRepository users) { this.plans = plans; this.users = users; }

    @Transactional
    public PlanRes create(Long uid, PlanReq r) {
        StudyPlan p = new StudyPlan();
        p.user = users.getReferenceById(uid);
        apply(p, r);
        return toRes(plans.save(p));
    }

    @Transactional(readOnly = true)
    public List<PlanRes> list(Long uid) { return plans.findByUserIdOrderByCreatedAtDesc(uid).stream().map(this::toRes).toList(); }

    @Transactional(readOnly = true)
    public PlanRes get(Long uid, Long id) { return toRes(owned(uid, id)); }

    @Transactional
    public PlanRes update(Long uid, Long id, PlanReq r) {
        StudyPlan p = owned(uid, id);
        apply(p, r);
        return toRes(plans.save(p));
    }

    @Transactional
    public void delete(Long uid, Long id) { plans.delete(owned(uid, id)); }

    private StudyPlan owned(Long uid, Long id) {
        return plans.findByIdAndUserId(id, uid).orElseThrow(() -> new NotFoundException("Study plan not found"));
    }

    private void apply(StudyPlan p, PlanReq r) {
        p.title = r.title().trim();
        p.goal = r.goal();
        p.hoursPerDay = r.hoursPerDay();
        p.days = r.days();
        p.items.clear();                       // orphanRemoval deletes the old rows
        for (PlanItemReq i : r.items()) {
            StudyPlanItem it = new StudyPlanItem();
            it.plan = p;
            it.dayNumber = i.dayNumber();
            it.title = i.title().trim();
            it.description = i.description();
            it.durationMinutes = i.durationMinutes();
            it.priority = i.priority();
            it.completed = i.completed();
            p.items.add(it);
        }
    }

    private PlanRes toRes(StudyPlan p) {
        return new PlanRes(p.id, p.title, p.goal, p.hoursPerDay, p.days, p.createdAt,
                p.items.stream().map(i -> new PlanItemRes(i.id, i.dayNumber, i.title, i.description,
                        i.durationMinutes, i.priority, i.completed)).toList());
    }
}
