package com.backandpet.domain.task.repository;

import com.backandpet.domain.task.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    Optional<Task> findByIdAndGoalUserId(Long taskId, Long userId);

    List<Task> findAllByGoalIdAndGoalUserIdOrderByCreatedAtAsc(Long goalId, Long userId);

    List<Task> findAllByGoalIdAndGoalUserIdAndDueDateOrderByCreatedAtAsc(
            Long goalId, Long userId, LocalDate dueDate);

    /** 로그인 사용자의 모든 목표를 합쳐 지정한 월의 할 일을 조회합니다. */
    @Query("""
            select t from Task t
            join fetch t.goal g
            where g.user.id = :userId
              and t.dueDate between :startDate and :endDate
            order by t.dueDate asc, t.createdAt asc
            """)
    List<Task> findCalendarTasks(@Param("userId") Long userId,
                                 @Param("startDate") LocalDate startDate,
                                 @Param("endDate") LocalDate endDate);
}
