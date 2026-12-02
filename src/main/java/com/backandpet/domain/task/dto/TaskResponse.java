package com.backandpet.domain.task.dto;

import com.backandpet.domain.task.entity.Task;
import com.backandpet.domain.task.entity.TaskTag;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class TaskResponse {
    private final Long taskId;
    private final Long goalId;
    private final String title;
    private final TaskTag tag;
    private final LocalDate dueDate;
    private final boolean completed;
    private final LocalDateTime completedAt;
    private final Long version;

    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(), task.getGoal().getId(), task.getTitle(), task.getTag(),
                task.getDueDate(), task.isCompleted(), task.getCompletedAt(), task.getVersion()
        );
    }
}
