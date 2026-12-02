package com.backandpet.domain.task.controller;

import com.backandpet.domain.task.dto.CalendarResponse;
import com.backandpet.domain.task.service.TaskService;
import com.backandpet.global.common.ApiResponse;
import com.backandpet.global.security.CustomUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Calendar", description = "월간 투두 달성 현황 API")
@RestController
@RequestMapping("/api/calendar")
@RequiredArgsConstructor
public class CalendarController {

    private final TaskService taskService;

    @Operation(summary = "월간 달성 현황 조회")
    @GetMapping
    public ResponseEntity<ApiResponse<CalendarResponse>> getCalendar(
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestParam int year,
            @RequestParam int month) {
        return ResponseEntity.ok(ApiResponse.ok(
                taskService.getCalendar(user.getUserId(), year, month)));
    }
}
