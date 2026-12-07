package com.backandpet.domain.goal.dto;

import com.backandpet.domain.goal.entity.GoalCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/** 목표 생성과 수정에서 같은 입력 규칙을 사용합니다. GitHub 저장소는 개발 목표에서만 입력할 수 있습니다. */
@Getter
@NoArgsConstructor
public class GoalCreateRequest {

    @NotBlank(message = "목표 제목은 필수입니다.")
    @Size(max = 100, message = "목표 제목은 100자 이하여야 합니다.")
    private String title;

    @NotNull(message = "목표 카테고리는 필수입니다.")
    private GoalCategory category;

    @Size(max = 150, message = "GitHub 저장소 이름은 150자 이하여야 합니다.")
    private String githubRepo;

    @NotNull(message = "목표 시작일은 필수입니다.")
    private LocalDate startDate;

    @NotNull(message = "목표 종료일은 필수입니다.")
    private LocalDate endDate;
}
