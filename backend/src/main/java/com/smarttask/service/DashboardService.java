package com.smarttask.service;

import com.smarttask.dto.Dtos.*;
import com.smarttask.entity.Status;
import com.smarttask.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;

/** All numbers are computed from the logged-in user's tasks in MySQL. */
@Service
public class DashboardService {
    private final TaskRepository tasks;
    public DashboardService(TaskRepository tasks) { this.tasks = tasks; }

    @Transactional(readOnly = true)
    public SummaryRes summary(Long uid) {
        LocalDate today = LocalDate.now();
        long total = tasks.countByUserId(uid);
        long completed = tasks.countByUserIdAndStatus(uid, Status.COMPLETED);
        double pct = total == 0 ? 0 : Math.round(completed * 1000.0 / total) / 10.0;
        return new SummaryRes(total,
                tasks.countByUserIdAndStatus(uid, Status.TODO),
                tasks.countByUserIdAndStatus(uid, Status.IN_PROGRESS),
                completed,
                tasks.countOverdue(uid, today),
                pct,
                tasks.findDueBetween(uid, today, today.plusDays(7)).stream().map(TaskRes::from).toList(),
                tasks.findTop5ByUserIdOrderByCreatedAtDesc(uid).stream().map(TaskRes::from).toList());
    }

    /** Tasks created and completed on each of the last 7 days (oldest first). */
    @Transactional(readOnly = true)
    public List<DayStat> weekly(Long uid) {
        List<DayStat> out = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate d = LocalDate.now().minusDays(i);
            var from = d.atStartOfDay();
            var to = d.plusDays(1).atStartOfDay().minusNanos(1);
            out.add(new DayStat(d, tasks.countByUserIdAndCreatedAtBetween(uid, from, to),
                    tasks.countByUserIdAndCompletedAtBetween(uid, from, to)));
        }
        return out;
    }
}
