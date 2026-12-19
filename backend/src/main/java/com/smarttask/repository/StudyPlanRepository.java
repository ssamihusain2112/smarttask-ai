package com.smarttask.repository;

import com.smarttask.entity.StudyPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface StudyPlanRepository extends JpaRepository<StudyPlan, Long> {
    List<StudyPlan> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<StudyPlan> findByIdAndUserId(Long id, Long userId);
}
