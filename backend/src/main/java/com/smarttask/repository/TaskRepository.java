package com.smarttask.repository;

import com.smarttask.entity.*;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.*;
import java.util.*;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query("""
        select t from Task t where t.user.id = :uid
          and lower(t.title) like lower(concat('%', :q, '%'))
          and (:status is null or t.status = :status)
          and (:priority is null or t.priority = :priority)
          and (:category = '' or lower(t.category) = lower(:category))
        """)
    List<Task> search(@Param("uid") Long uid, @Param("q") String q, @Param("status") Status status,
                      @Param("priority") Priority priority, @Param("category") String category, Sort sort);

    Optional<Task> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);
    long countByUserIdAndStatus(Long userId, Status status);

    @Query("select count(t) from Task t where t.user.id = :uid and t.status <> com.smarttask.entity.Status.COMPLETED and t.dueDate < :today")
    long countOverdue(@Param("uid") Long uid, @Param("today") LocalDate today);

    @Query("select t from Task t where t.user.id = :uid and t.status <> com.smarttask.entity.Status.COMPLETED and t.dueDate between :from and :to order by t.dueDate asc, t.priority desc")
    List<Task> findDueBetween(@Param("uid") Long uid, @Param("from") LocalDate from, @Param("to") LocalDate to);

    List<Task> findTop5ByUserIdOrderByCreatedAtDesc(Long userId);
    long countByUserIdAndCompletedAtBetween(Long userId, LocalDateTime from, LocalDateTime to);
    long countByUserIdAndCreatedAtBetween(Long userId, LocalDateTime from, LocalDateTime to);
}
