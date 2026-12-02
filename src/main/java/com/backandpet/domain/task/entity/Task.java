package com.backandpet.domain.task.entity;

import com.backandpet.domain.goal.entity.Goal;
import com.backandpet.global.common.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** 날짜별 할 일과 완료 상태를 관리하는 엔티티입니다. */
@Entity
@Table(name = "tasks")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Task extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "task_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "goal_id", nullable = false)
    private Goal goal;

    @Column(nullable = false, length = 150)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskTag tag;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "is_completed", nullable = false)
    private boolean completed;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    // 같은 할 일을 동시에 두 번 완료할 때 충돌을 감지하는 낙관적 락 버전입니다.
    @Version
    @Column(nullable = false)
    private Long version;

    @Builder
    public Task(Goal goal, String title, TaskTag tag, LocalDate dueDate) {
        this.goal = goal;
        this.title = title;
        this.tag = tag;
        this.dueDate = dueDate;
        this.completed = false;
    }

    public void update(String title, TaskTag tag, LocalDate dueDate) {
        this.title = title;
        this.tag = tag;
        this.dueDate = dueDate;
    }

    /** 완료/미완료 값을 멱등하게 변경하고 완료 시각도 함께 맞춥니다. */
    public void changeCompletion(boolean completed) {
        if (this.completed == completed) {
            return;
        }
        this.completed = completed;
        this.completedAt = completed ? LocalDateTime.now() : null;
    }
}
