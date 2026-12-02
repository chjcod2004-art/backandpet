package com.backandpet.domain.task.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 체크박스의 최종 상태를 보내므로 여러 번 요청해도 상태가 뒤집히지 않습니다. */
@Getter
@NoArgsConstructor
public class TaskCompletionRequest {
    @NotNull(message = "완료 여부는 필수입니다.")
    private Boolean completed;
}
