package com.backandpet.domain.task.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class CalendarResponse {
    private final int year;
    private final int month;
    private final List<CalendarDayResponse> days;
}
