package com.backandpet.domain.goal.controller;

import com.backandpet.domain.goal.dto.GoalCreateRequest;
import com.backandpet.domain.goal.dto.GoalExtendRequest;
import com.backandpet.domain.goal.dto.GoalResponse;
import com.backandpet.domain.goal.service.GoalService;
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

import java.util.List;

@Tag(name = "Goal", description = "목표 생성 · 조회 · 수정 · 삭제 · 기간 연장 API")
@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
public class GoalController {

    private final GoalService goalService;

    @Operation(summary = "새 목표 생성")
    @PostMapping
    public ResponseEntity<ApiResponse<GoalResponse>> create(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody GoalCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(goalService.create(user.getUserId(), request)));
    }

    @Operation(summary = "내 목표 목록 조회")
    @GetMapping
    public ResponseEntity<ApiResponse<List<GoalResponse>>> findMine(
            @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(ApiResponse.ok(goalService.findMine(user.getUserId())));
    }

    @Operation(summary = "내 목표 상세 조회")
    @GetMapping("/{goalId}")
    public ResponseEntity<ApiResponse<GoalResponse>> findOne(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long goalId) {
        return ResponseEntity.ok(ApiResponse.ok(goalService.findOne(user.getUserId(), goalId)));
    }

    // 주소에서 목표 번호를 받고, 로그인 정보에서 주인 번호를 가져옵니다.
    @Operation(summary = "내 목표 수정")
    @PutMapping("/{goalId}")
    public ResponseEntity<ApiResponse<GoalResponse>> update(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long goalId,
            @Valid @RequestBody GoalCreateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(goalService.update(user.getUserId(), goalId, request)));
    }

    // 삭제가 끝나면 할 일 삭제 API와 같은 형식으로 성공을 알려줍니다.
    @Operation(summary = "내 목표와 연결된 할 일 삭제")
    @DeleteMapping("/{goalId}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long goalId) {
        goalService.delete(user.getUserId(), goalId);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @Operation(summary = "목표 기간 연장")
    @PatchMapping("/{goalId}/extend")
    public ResponseEntity<ApiResponse<GoalResponse>> extend(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long goalId,
            @Valid @RequestBody GoalExtendRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(goalService.extend(user.getUserId(), goalId, request)));
    }
}
