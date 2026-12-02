package com.backandpet.domain.task.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

/** 달력의 하루 칸에 표시할 완료 집계입니다. */
@Getter
@AllArgsConstructor
public class CalendarDayResponse {
    private final LocalDate date;
    private final long totalCount;
    private final long completedCount;
    private final int completionRate;
}
