package com.webtruyen.bespring.service.auth;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.webtruyen.bespring.common.exception.AppException;
import com.webtruyen.bespring.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Service xử lý Google OAuth2 bằng REST API trực tiếp,
 * phù hợp với kiến trúc JWT hiện có (stateless).
 */
@Service
@RequiredArgsConstructor
public class GoogleOAuthService {

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Value("${app.google.client-id:}")
    private String clientId;

    @Value("${app.google.client-secret:}")
    private String clientSecret;

    @Value("${app.google.callback-url:http://localhost:8080/api/auth/google/callback}")
    private String callbackUrl;

    /**
     * Tạo URL redirect tới trang đăng nhập Google.
     */
    public String getGoogleAuthUrl() {
        return "https://accounts.google.com/o/oauth2/v2/auth"
            + "?client_id=" + URLEncoder.encode(clientId, StandardCharsets.UTF_8)
            + "&redirect_uri=" + URLEncoder.encode(callbackUrl, StandardCharsets.UTF_8)
            + "&response_type=code"
            + "&scope=" + URLEncoder.encode("openid email profile", StandardCharsets.UTF_8)
            + "&access_type=offline"
            + "&prompt=consent";
    }

    /**
     * Đổi authorization code lấy access token từ Google.
     */
    public String exchangeCodeForToken(String code) {
        try {
            String body = "code=" + URLEncoder.encode(code, StandardCharsets.UTF_8)
                + "&client_id=" + URLEncoder.encode(clientId, StandardCharsets.UTF_8)
                + "&client_secret=" + URLEncoder.encode(clientSecret, StandardCharsets.UTF_8)
                + "&redirect_uri=" + URLEncoder.encode(callbackUrl, StandardCharsets.UTF_8)
                + "&grant_type=authorization_code";

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://oauth2.googleapis.com/token"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new AppException(ErrorCode.INVALID_CREDENTIALS);
            }

            Map<String, Object> tokenResponse = objectMapper.readValue(
                response.body(), new TypeReference<>() {}
            );
            return (String) tokenResponse.get("access_token");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException(ErrorCode.INVALID_CREDENTIALS);
        }
    }

    /**
     * Lấy thông tin user từ Google API bằng access token.
     */
    public GoogleUserInfo getUserInfo(String accessToken) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://www.googleapis.com/oauth2/v2/userinfo"))
                .header("Authorization", "Bearer " + accessToken)
                .GET()
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new AppException(ErrorCode.INVALID_CREDENTIALS);
            }

            Map<String, Object> userInfo = objectMapper.readValue(
                response.body(), new TypeReference<>() {}
            );

            return new GoogleUserInfo(
                (String) userInfo.get("email"),
                (String) userInfo.get("name"),
                (String) userInfo.get("picture")
            );
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException(ErrorCode.INVALID_CREDENTIALS);
        }
    }

    public record GoogleUserInfo(String email, String name, String picture) {}
}
