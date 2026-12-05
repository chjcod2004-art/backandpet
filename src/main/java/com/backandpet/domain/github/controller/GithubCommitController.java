package com.backandpet.domain.github.controller;

import com.backandpet.global.common.ApiResponse;
import com.backandpet.global.security.CustomUserDetails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@RestController
public class GithubCommitController {

    private final String repository;
    private final String loginId;
    private final String token;
    private final RestClient github;

    public GithubCommitController(
            @Value("${GITHUB_PRIVATE_REPOSITORY:}") String repository,
            @Value("${GITHUB_PRIVATE_LOGIN_ID:}") String loginId,
            @Value("${GITHUB_PRIVATE_TOKEN:}") String token) {
        this.repository = repository.trim();
        this.loginId = loginId.trim();
        this.token = token.trim();
        var httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        var requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(10));
        this.github = RestClient.builder().baseUrl("https://api.github.com")
                .requestFactory(requestFactory).build();
    }

    @GetMapping("/api/github/private-commits")
    public ResponseEntity<? extends ApiResponse<?>> listCommits(
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestParam("repository") String requestedRepository,
            @RequestParam(value = "branch", defaultValue = "") String branch) {
        if (!repository.matches("[A-Za-z0-9-]+/[A-Za-z0-9_.-]+")
                || repository.endsWith("/.") || repository.endsWith("/..") || loginId.isBlank() || token.isBlank()) {
            return failure(HttpStatus.SERVICE_UNAVAILABLE, "GITHUB_NOT_CONFIGURED", "백엔드에 비공개 GitHub 저장소 연결을 설정해 주세요.");
        }
        if (user == null || !loginId.equals(user.getUsername()) || !repository.equalsIgnoreCase(requestedRepository)) {
            return failure(HttpStatus.FORBIDDEN, "GITHUB_ACCESS_DENIED", "이 계정에 연결된 비공개 저장소만 조회할 수 있어요.");
        }
        if (branch.length() > 255 || branch.chars().anyMatch(Character::isISOControl)) {
            return failure(HttpStatus.BAD_REQUEST, "GITHUB_INVALID_BRANCH", "브랜치 이름을 확인해 주세요.");
        }

        String[] parts = repository.split("/");
        try {
            var commits = github.get().uri(builder -> {
                var uri = builder.pathSegment("repos", "{owner}", "{repo}", "commits").queryParam("per_page", 30);
                if (!branch.isBlank()) uri.queryParam("sha", "{ref}");
                return uri.build(Map.of("owner", parts[0], "repo", parts[1], "ref", branch));
            }).headers(headers -> {
                headers.setBearerAuth(token);
                headers.set("Accept", "application/vnd.github+json");
            }).retrieve().body(CommitEntry[].class);
            return ResponseEntity.ok(ApiResponse.ok(commits == null ? List.of() : List.of(commits)));
        } catch (RestClientResponseException exception) {
            return switch (exception.getStatusCode().value()) {
                case 409 -> ResponseEntity.ok(ApiResponse.ok(List.of()));
                case 401, 403, 404 -> failure(HttpStatus.BAD_GATEWAY, "GITHUB_LOOKUP_FAILED", "GitHub에서 저장소를 읽을 수 없어요. 토큰 권한과 브랜치 이름을 확인해 주세요.");
                default -> failure(HttpStatus.BAD_GATEWAY, "GITHUB_UNAVAILABLE", "GitHub가 커밋 목록을 보내지 못했어요. 다시 시도해 주세요.");
            };
        } catch (RestClientException exception) {
            return failure(HttpStatus.BAD_GATEWAY, "GITHUB_UNAVAILABLE", "GitHub에 연결하지 못했어요. 다시 시도해 주세요.");
        }
    }

    private static ResponseEntity<ApiResponse<Void>> failure(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(ApiResponse.fail(code, message));
    }

    public record CommitEntry(String sha, CommitDetails commit) {}
    public record CommitDetails(CommitAuthor author) {}
    public record CommitAuthor(String date) {}
}
