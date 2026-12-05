package com.backandpet.domain.user.repository;

import com.backandpet.domain.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByLoginId(String loginId);
    Optional<User> findByLoginId(String loginId);
    Page<User> findByLoginIdContainingIgnoreCaseOrNicknameContainingIgnoreCase(String loginId, String nickname, Pageable pageable);
}
