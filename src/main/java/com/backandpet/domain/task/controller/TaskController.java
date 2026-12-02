package com.backandpet.domain.task.controller;

import com.backandpet.domain.task.dto.*;
import com.backandpet.domain.task.service.TaskService;
import com.backandpet.global.common.ApiResponse;
import com.backandpet.global.security.CustomUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Task", description = "투두 등록 · 조회 · 수정 · 완료 · 삭제 API")
@RestController
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @Operation(summary = "목표에 새 할 일 등록")
    @PostMapping("/api/goals/{goalId}/tasks")
    public ResponseEntity<ApiResponse<TaskResponse>> create(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long goalId,
            @Valid @RequestBody TaskCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(taskService.create(user.getUserId(), goalId, request)));
    }

    @Operation(summary = "목표별 할 일 조회", description = "date를 생략하면 목표의 전체 할 일을 반환합니다.")
    @GetMapping("/api/goals/{goalId}/tasks")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> findByGoal(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long goalId,
            @RequestParam(required = false) LocalDate date) {
        return ResponseEntity.ok(ApiResponse.ok(taskService.findByGoal(user.getUserId(), goalId, date)));
    }

    @Operation(summary = "할 일 내용 수정")
    @PutMapping("/api/tasks/{taskId}")
    public ResponseEntity<ApiResponse<TaskResponse>> update(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long taskId,
            @Valid @RequestBody TaskUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(taskService.update(user.getUserId(), taskId, request)));
    }

    @Operation(summary = "할 일 완료 또는 완료 취소")
    @PatchMapping("/api/tasks/{taskId}/completion")
    public ResponseEntity<ApiResponse<TaskResponse>> changeCompletion(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long taskId,
            @Valid @RequestBody TaskCompletionRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                taskService.changeCompletion(user.getUserId(), taskId, request)));
    }

    @Operation(summary = "할 일 삭제")
    @DeleteMapping("/api/tasks/{taskId}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long taskId) {
        taskService.delete(user.getUserId(), taskId);
        return ResponseEntity.ok(ApiResponse.ok());
    }
}
