package com.backandpet.domain.goal.entity;

/**
 * 목표의 종류입니다. DB에는 영문 enum 이름으로 저장해 프론트와 값이 흔들리지 않게 합니다.
 */
public enum GoalCategory {
    STUDY,
    EXERCISE,
    LIFE,
    DEV
}
