package com.backandpet.domain.user.controller;

import com.backandpet.domain.user.dto.UserResponse;
import com.backandpet.domain.user.entity.Role;
import com.backandpet.domain.user.entity.User;
import com.backandpet.domain.user.repository.UserRepository;
import com.backandpet.global.common.ApiResponse;
import com.backandpet.global.exception.BusinessException;
import com.backandpet.global.exception.ErrorCode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {
    private final UserRepository users;

    @GetMapping
    public ApiResponse<MemberPage> listUsers(@RequestParam(defaultValue = "") String search,
                                             @RequestParam(defaultValue = "0") int page) {
        String term = search.strip();
        if (page < 0 || page > 10_000 || term.length() > 50) {
            throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE);
        }
        var paging = PageRequest.of(page, 20, Sort.by("id").ascending());
        var result = term.isEmpty() ? users.findAll(paging)
                : users.findByLoginIdContainingIgnoreCaseOrNicknameContainingIgnoreCase(term, term, paging);
        return ApiResponse.ok(new MemberPage(result.map(MemberSummary::from).getContent(), result.hasNext()));
    }

    @PatchMapping("/{userId}/nickname")
    @Transactional
    public ApiResponse<UserResponse> renameUser(@PathVariable long userId, @Valid @RequestBody NicknameUpdate request) {
        String nickname = request.nickname().strip();
        if (nickname.length() < 2) throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE);
        var member = users.findById(userId).orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        member.changeNickname(nickname);
        return ApiResponse.ok(UserResponse.from(member));
    }

    // 회원 조회에 필요한 값만 화면에 보냅니다. 비밀번호나 연결 토큰은 포함하지 않아요.
    public record MemberPage(List<MemberSummary> members, boolean hasNext) {}

    public record MemberSummary(Long userId, String loginId, String nickname, Role role, LocalDateTime createdAt) {
        static MemberSummary from(User member) {
            return new MemberSummary(member.getId(), member.getLoginId(), member.getNickname(),
                    member.getRole(), member.getCreatedAt());
        }
    }

    public record NicknameUpdate(
            @NotBlank(message = "닉네임을 입력해 주세요.")
            @Size(min = 2, max = 30, message = "닉네임은 2~30자로 입력해 주세요.") String nickname) {}
}
