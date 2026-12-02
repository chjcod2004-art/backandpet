package com.backandpet.domain.task.dto;

import com.backandpet.domain.task.entity.TaskTag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class TaskUpdateRequest {
    @NotBlank(message = "할 일 제목은 필수입니다.")
    @Size(max = 150, message = "할 일 제목은 150자 이하여야 합니다.")
    private String title;

    @NotNull(message = "할 일 태그는 필수입니다.")
    private TaskTag tag;

    @NotNull(message = "예정일은 필수입니다.")
    private LocalDate dueDate;
}
