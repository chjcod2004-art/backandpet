package com.backandpet.domain.goal.entity;

import com.backandpet.domain.user.entity.User;
import com.backandpet.global.common.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/** 사용자가 세운 목표와 기간을 보관하는 엔티티입니다. */
@Entity
@Table(name = "goals")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Goal extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "goal_id")
    private Long id;

    // LAZY 로딩으로 목표 조회 시 불필요한 회원 전체 조회를 막습니다.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 100)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GoalCategory category;

    @Column(name = "github_repo", length = 150)
    private String githubRepo;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "extended_count", nullable = false)
    private int extendedCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GoalStatus status;

    @Column(name = "ai_graduation_note", columnDefinition = "TEXT")
    private String aiGraduationNote;

    @Builder
    public Goal(User user, String title, GoalCategory category, String githubRepo,
                LocalDate startDate, LocalDate endDate) {
        this.user = user;
        this.title = title;
        this.category = category;
        this.githubRepo = githubRepo;
        this.startDate = startDate;
        this.endDate = endDate;
        this.extendedCount = 0;
        this.status = GoalStatus.IN_PROGRESS;
    }

    /** 화면에서 바꿀 수 있는 항목만 고칩니다. 목표 번호와 연장 횟수는 그대로 둡니다. */
    public void update(String title, GoalCategory category, String githubRepo,
                       LocalDate startDate, LocalDate endDate) {
        this.title = title;
        this.category = category;
        this.githubRepo = githubRepo;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    /** 요청받은 일수만큼 종료일을 늘리고 연장 횟수를 기록합니다. */
    public void extend(int days) {
        this.endDate = this.endDate.plusDays(days);
        this.extendedCount++;
    }
}
