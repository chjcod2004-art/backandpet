package com.backandpet.domain.goal.repository;

import com.backandpet.domain.goal.entity.Goal;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface GoalRepository extends JpaRepository<Goal, Long> {

    // 반드시 userId까지 조건에 넣어 다른 사용자의 목표 접근을 차단합니다.
    Optional<Goal> findByIdAndUserId(Long goalId, Long userId);

    // 같은 목표의 수정, 연장, 삭제가 동시에 들어오면 한 요청씩 처리합니다.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Goal> findForUpdateByIdAndUserId(Long goalId, Long userId);

    List<Goal> findAllByUserIdOrderByCreatedAtDesc(Long userId);
}
