package com.backandpet.global.config;

import com.backandpet.domain.user.entity.Role;
import com.backandpet.domain.user.entity.User;
import com.backandpet.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty("backandpet.admin.login")
public class AdminAccountInitializer implements ApplicationRunner {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    @Value("${backandpet.admin.login}")
    private String login;

    @Value("${backandpet.admin.password:}")
    private String password;

    @Override
    public void run(ApplicationArguments args) {
        // 계정은 처음 한 번만 만들어요. 기존 일반 회원을 관리자 계정으로 바꾸지 않아요.
        if (!login.matches("[A-Za-z0-9_.-]{4,50}")) {
            throw new IllegalArgumentException("관리자 아이디는 영문·숫자와 . _ - 를 사용해 4~50자로 입력해 주세요.");
        }
        var existing = users.findByLoginId(login);
        if (existing.isPresent()) {
            if (existing.get().getRole() != Role.ADMIN) {
                throw new IllegalStateException("이 관리자 아이디를 이미 일반 회원이 사용 중입니다.");
            }
            return;
        }

        // 비밀번호 원문은 DB에 넣지 않고, BCrypt가 만든 확인용 값만 저장해요.
        if (password.isBlank() || password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("관리자 비밀번호는 12자 이상, UTF-8 기준 72바이트 이하여야 합니다.");
        }
        users.save(User.builder()
                .loginId(login)
                .password(passwordEncoder.encode(password))
                .nickname("발표 관리자")
                .role(Role.ADMIN)
                .build());
    }
}
