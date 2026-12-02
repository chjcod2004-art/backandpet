package com.backandpet.domain.goal.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 목표 종료일을 며칠 늘릴지 전달하는 요청입니다. */
@Getter
@NoArgsConstructor
public class GoalExtendRequest {

    @Min(value = 1, message = "연장 일수는 1일 이상이어야 합니다.")
    @Max(value = 365, message = "한 번에 최대 365일까지 연장할 수 있습니다.")
    private int days;
}
