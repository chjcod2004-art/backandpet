package com.backandpet.domain.pet.controller;

import com.backandpet.global.common.ApiResponse;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;

@RestController
public class MaplePetController {
    private static final String NEXON_HOST = "open.api.nexon.com";
    private final RestClient nexon;
    private final String apiKey;

    public MaplePetController(@Value("${NEXON_OPEN_API_KEY:}") String apiKey) {
        this.apiKey = apiKey.trim();
        // API 키는 서버가 들고 있고, 넥슨 이외의 주소로 요청을 따라가지 않습니다.
        var client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3))
                .followRedirects(HttpClient.Redirect.NEVER).build();
        var factory = new JdkClientHttpRequestFactory(client);
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.nexon = RestClient.builder().baseUrl("https://" + NEXON_HOST)
                .requestFactory(factory).defaultHeader("x-nxopen-api-key", this.apiKey).build();
    }

    @GetMapping("/api/pets/maple")
    public ResponseEntity<? extends ApiResponse<?>> lookup(@RequestParam String nickname) {
        String name = nickname.strip();
        if (!name.matches("[\\p{L}\\p{N}]{1,24}")) {
            return error(HttpStatus.BAD_REQUEST, "MAPLE_INVALID_NAME", "메이플 캐릭터 닉네임을 확인해 주세요.");
        }
        if (apiKey.isEmpty()) {
            return error(HttpStatus.SERVICE_UNAVAILABLE, "MAPLE_NOT_CONFIGURED", "넥슨 API 키 설정이 필요해요. 기본 펫은 바로 사용할 수 있어요.");
        }
        try {
            // 첫 요청으로 닉네임의 번호를 찾고, 그 번호로 공식 그림 주소를 찾습니다.
            JsonNode id = nexon.get().uri("/maplestory/v1/id?character_name={name}", name)
                    .retrieve().body(JsonNode.class);
            String ocid = id == null ? "" : id.path("ocid").asText();
            if (ocid.isBlank()) return notFound();
            JsonNode details = nexon.get().uri("/maplestory/v1/character/basic?ocid={ocid}", ocid)
                    .retrieve().body(JsonNode.class);
            String image = details == null ? "" : details.path("character_image").asText();
            if (image.isBlank()) return notFound();

            // 앱에는 넥슨이 제공한 공식 HTTPS 이미지 주소만 돌려줍니다.
            URI url = URI.create(image);
            if (!"https".equals(url.getScheme()) || !NEXON_HOST.equals(url.getHost())
                    || url.getPort() != -1 || url.getUserInfo() != null || url.getPath() == null
                    || !url.getPath().startsWith("/static/maplestory/character/look/")) {
                return unavailable();
            }
            return ResponseEntity.ok(ApiResponse.ok(new MaplePet(name, image)));
        } catch (org.springframework.web.client.RestClientResponseException e) {
            if (e.getStatusCode().value() == 404) return notFound();
            if (e.getResponseBodyAsString().contains("OPENAPI00004")) {
                return error(HttpStatus.BAD_REQUEST, "MAPLE_INVALID_QUERY", "넥슨에서 닉네임을 확인하지 못했어요. 입력을 확인해 주세요.");
            }
            return unavailable();
        } catch (RestClientException | IllegalArgumentException e) {
            return unavailable();
        }
    }

    private ResponseEntity<ApiResponse<Void>> notFound() {
        return error(HttpStatus.NOT_FOUND, "MAPLE_NOT_FOUND", "캐릭터 외형을 찾지 못했어요. 닉네임을 확인해 주세요.");
    }

    private ResponseEntity<ApiResponse<Void>> unavailable() {
        return error(HttpStatus.BAD_GATEWAY, "MAPLE_UNAVAILABLE", "넥슨에서 그림을 가져오지 못했어요. 잠시 후 다시 시도해 주세요.");
    }

    private ResponseEntity<ApiResponse<Void>> error(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(ApiResponse.fail(code, message));
    }

    public record MaplePet(String name, String imageUrl) {}
}
