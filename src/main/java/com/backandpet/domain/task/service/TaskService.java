package com.backandpet.domain.task.service;

import com.backandpet.domain.goal.entity.Goal;
import com.backandpet.domain.goal.service.GoalService;
import com.backandpet.domain.task.dto.*;
import com.backandpet.domain.task.entity.Task;
import com.backandpet.domain.task.repository.TaskRepository;
import com.backandpet.global.exception.BusinessException;
import com.backandpet.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository taskRepository;
    private final GoalService goalService;

    /** 소유권이 확인된 목표 아래에만 할 일을 생성합니다. */
    @Transactional
    public TaskResponse create(Long userId, Long goalId, TaskCreateRequest request) {
        Goal goal = goalService.getOwnedGoal(userId, goalId);
        Task task = Task.builder()
                .goal(goal)
                .title(request.getTitle().trim())
                .tag(request.getTag())
                .dueDate(request.getDueDate())
                .build();
        return TaskResponse.from(taskRepository.save(task));
    }

    public List<TaskResponse> findByGoal(Long userId, Long goalId, LocalDate date) {
        // 결과가 0건이어도 남의 goalId를 조회하지 못하도록 먼저 소유권을 확인합니다.
        goalService.getOwnedGoal(userId, goalId);
        List<Task> tasks = date == null
                ? taskRepository.findAllByGoalIdAndGoalUserIdOrderByCreatedAtAsc(goalId, userId)
                : taskRepository.findAllByGoalIdAndGoalUserIdAndDueDateOrderByCreatedAtAsc(goalId, userId, date);
        return tasks.stream().map(TaskResponse::from).toList();
    }

    @Transactional
    public TaskResponse update(Long userId, Long taskId, TaskUpdateRequest request) {
        Task task = getOwnedTask(userId, taskId);
        task.update(request.getTitle().trim(), request.getTag(), request.getDueDate());
        // DB가 갱신한 낙관적 락 버전을 응답에 담습니다.
        taskRepository.flush();
        return TaskResponse.from(task);
    }

    @Transactional
    public TaskResponse changeCompletion(Long userId, Long taskId, TaskCompletionRequest request) {
        Task task = getOwnedTask(userId, taskId);
        task.changeCompletion(request.getCompleted());
        taskRepository.flush();
        return TaskResponse.from(task);
    }

    @Transactional
    public void delete(Long userId, Long taskId) {
        taskRepository.delete(getOwnedTask(userId, taskId));
    }

    /** 해당 월의 날짜별 전체 개수와 완료율을 계산합니다. */
    public CalendarResponse getCalendar(Long userId, int year, int month) {
        YearMonth yearMonth;
        try {
            yearMonth = YearMonth.of(year, month);
        } catch (RuntimeException e) {
            throw new BusinessException(ErrorCode.INVALID_CALENDAR_MONTH);
        }

        Map<LocalDate, List<Task>> byDate = taskRepository.findCalendarTasks(
                        userId, yearMonth.atDay(1), yearMonth.atEndOfMonth())
                .stream()
                .collect(Collectors.groupingBy(Task::getDueDate));

        List<CalendarDayResponse> days = new ArrayList<>();
        byDate.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    long total = entry.getValue().size();
                    long completed = entry.getValue().stream().filter(Task::isCompleted).count();
                    int rate = total == 0 ? 0 : (int) Math.round(completed * 100.0 / total);
                    days.add(new CalendarDayResponse(entry.getKey(), total, completed, rate));
                });

        return new CalendarResponse(year, month, days);
    }

    private Task getOwnedTask(Long userId, Long taskId) {
        return taskRepository.findByIdAndGoalUserId(taskId, userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TASK_NOT_FOUND));
    }
}
