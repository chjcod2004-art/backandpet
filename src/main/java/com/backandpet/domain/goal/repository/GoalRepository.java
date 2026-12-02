package com.backandpet.domain.goal.repository;

import com.backandpet.domain.goal.entity.Goal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GoalRepository extends JpaRepository<Goal, Long> {

    // 반드시 userId까지 조건에 넣어 다른 사용자의 목표 접근을 차단합니다.
    Optional<Goal> findByIdAndUserId(Long goalId, Long userId);

    List<Goal> findAllByUserIdOrderByCreatedAtDesc(Long userId);
}
