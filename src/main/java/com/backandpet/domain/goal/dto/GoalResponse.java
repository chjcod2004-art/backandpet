package com.backandpet.domain.goal.dto;

import com.backandpet.domain.goal.entity.Goal;
import com.backandpet.domain.goal.entity.GoalCategory;
import com.backandpet.domain.goal.entity.GoalStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** 프론트엔드에 노출할 목표 응답입니다. 엔티티 자체는 직접 반환하지 않습니다. */
@Getter
@AllArgsConstructor
public class GoalResponse {
    private final Long goalId;
    private final String title;
    private final GoalCategory category;
    private final String githubRepo;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final int extendedCount;
    private final GoalStatus status;
    private final LocalDateTime createdAt;

    public static GoalResponse from(Goal goal) {
        return new GoalResponse(
                goal.getId(), goal.getTitle(), goal.getCategory(), goal.getGithubRepo(),
                goal.getStartDate(), goal.getEndDate(), goal.getExtendedCount(),
                goal.getStatus(), goal.getCreatedAt()
        );
    }
}
