package com.backandpet.domain.goal.service;

import com.backandpet.domain.goal.dto.GoalCreateRequest;
import com.backandpet.domain.goal.dto.GoalExtendRequest;
import com.backandpet.domain.goal.dto.GoalResponse;
import com.backandpet.domain.goal.entity.Goal;
import com.backandpet.domain.goal.entity.GoalCategory;
import com.backandpet.domain.goal.repository.GoalRepository;
import com.backandpet.domain.user.entity.User;
import com.backandpet.domain.user.repository.UserRepository;
import com.backandpet.global.exception.BusinessException;
import com.backandpet.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GoalService {

    private final GoalRepository goalRepository;
    private final UserRepository userRepository;

    /** 목표 기간과 DEV/GitHub 규칙을 확인한 뒤 목표를 생성합니다. */
    @Transactional
    public GoalResponse create(Long userId, GoalCreateRequest request) {
        validatePeriod(request);
        validateGithubRepo(request);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        Goal goal = Goal.builder()
                .user(user)
                .title(request.getTitle().trim())
                .category(request.getCategory())
                .githubRepo(normalizeGithubRepo(request))
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .build();

        return GoalResponse.from(goalRepository.save(goal));
    }

    public List<GoalResponse> findMine(Long userId) {
        return goalRepository.findAllByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(GoalResponse::from)
                .toList();
    }

    public GoalResponse findOne(Long userId, Long goalId) {
        return GoalResponse.from(getOwnedGoal(userId, goalId));
    }

    /** 본인 목표를 찾아 값을 바꾸면, 작업이 끝날 때 JPA가 변경 사항을 저장합니다. */
    @Transactional
    public GoalResponse update(Long userId, Long goalId, GoalCreateRequest request) {
        Goal goal = getOwnedGoalForUpdate(userId, goalId);
        validatePeriod(request);
        validateGithubRepo(request);
        goal.update(request.getTitle().trim(), request.getCategory(), normalizeGithubRepo(request),
                request.getStartDate(), request.getEndDate());
        return GoalResponse.from(goal);
    }

    /** 목표를 삭제하면 DB의 ON DELETE CASCADE 규칙으로 연결된 할 일도 정리됩니다. */
    @Transactional
    public void delete(Long userId, Long goalId) {
        goalRepository.delete(getOwnedGoalForUpdate(userId, goalId));
    }

    /** 본인 목표인지 확인한 뒤 종료일만 연장합니다. */
    @Transactional
    public GoalResponse extend(Long userId, Long goalId, GoalExtendRequest request) {
        Goal goal = getOwnedGoalForUpdate(userId, goalId);
        goal.extend(request.getDays());
        return GoalResponse.from(goal);
    }

    public Goal getOwnedGoal(Long userId, Long goalId) {
        return goalRepository.findByIdAndUserId(goalId, userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.GOAL_NOT_FOUND));
    }

    // 쓰기 작업은 잠금을 잡고 읽어서 연장 횟수 같은 내부 값이 동시에 바뀌지 않게 합니다.
    private Goal getOwnedGoalForUpdate(Long userId, Long goalId) {
        return goalRepository.findForUpdateByIdAndUserId(goalId, userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.GOAL_NOT_FOUND));
    }

    private void validatePeriod(GoalCreateRequest request) {
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BusinessException(ErrorCode.INVALID_GOAL_PERIOD);
        }
    }

    private void validateGithubRepo(GoalCreateRequest request) {
        if (request.getCategory() != GoalCategory.DEV && StringUtils.hasText(request.getGithubRepo())) {
            throw new BusinessException(ErrorCode.GITHUB_REPO_ONLY_FOR_DEV);
        }
    }

    private String normalizeGithubRepo(GoalCreateRequest request) {
        return StringUtils.hasText(request.getGithubRepo()) ? request.getGithubRepo().trim() : null;
    }
}
