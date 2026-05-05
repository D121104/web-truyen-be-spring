package com.webtruyen.bespring.service.auth;

import com.webtruyen.bespring.dto.auth.RegisterRequest;
import com.webtruyen.bespring.common.exception.AppException;
import com.webtruyen.bespring.common.exception.ErrorCode;
import com.webtruyen.bespring.security.CurrentUser;
import com.webtruyen.bespring.security.JwtTokenProvider;
import com.webtruyen.bespring.shared.model.User;
import com.webtruyen.bespring.service.users.UsersService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsersService usersService;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final GoogleOAuthService googleOAuthService;

    @Value("${app.jwt.refresh-expired:100d}")
    private String refreshExpired;

    public User validateUser(String usernameOrEmail, String password) {
        User user = usersService.findByEmailOptional(usernameOrEmail)
            .orElseThrow(() -> new AppException(ErrorCode.INVALID_CREDENTIALS));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new AppException(ErrorCode.INVALID_CREDENTIALS);
        }

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new AppException(ErrorCode.ACCOUNT_NOT_ACTIVE);
        }

        return user;
    }

    public Map<String, Object> login(User user, HttpServletResponse response) {
        Map<String, Object> claims = buildClaims(user);

        String accessToken = jwtTokenProvider.generateAccessToken(claims, user.getId());
        String refreshToken = jwtTokenProvider.generateRefreshToken(claims, user.getId());

        usersService.updateUserToken(refreshToken, user.getId());
        writeRefreshCookie(response, refreshToken);

        Map<String, Object> userPayload = new LinkedHashMap<>();
        userPayload.put("_id", user.getId());
        userPayload.put("email", user.getEmail());
        userPayload.put("name", user.getName());
        userPayload.put("role", user.getRole());

        return Map.of(
            "access_token", accessToken,
            "user", userPayload
        );
    }

    public Map<String, Object> getProfile(CurrentUser currentUser) {
        User userProfile = usersService.findByEmail(currentUser.email());
        return Map.of("user", Map.of(
            "_id", userProfile.getId(),
            "email", userProfile.getEmail(),
            "name", userProfile.getName(),
            "role", userProfile.getRole(),
            "coin", userProfile.getCoin(),
            "avatar", userProfile.getAvatar(),
            "books", userProfile.getBooks(),
            "chapters", userProfile.getChapters(),
            "likeBooks", userProfile.getLikeBooks()
        ));
    }

    public Map<String, Object> register(RegisterRequest registerRequest) {
        return usersService.handleRegister(registerRequest);
    }

    public Map<String, Object> generateNewToken(String refreshToken, HttpServletResponse response) {
        try {
            var claims = jwtTokenProvider.parseRefreshToken(refreshToken);
            String userId = claims.getSubject();
            User user = usersService.findByRefreshToken(refreshToken);

            Map<String, Object> payload = buildClaims(user);
            String newRefreshToken = jwtTokenProvider.generateRefreshToken(payload, userId);
            usersService.updateUserToken(newRefreshToken, userId);
            writeRefreshCookie(response, newRefreshToken);

            return Map.of(
                "access_token", jwtTokenProvider.generateAccessToken(payload, userId),
                "user", Map.of(
                    "_id", user.getId(),
                    "email", user.getEmail(),
                    "name", user.getName(),
                    "role", user.getRole()
                )
            );
        } catch (Exception e) {
            throw new AppException(ErrorCode.INVALID_REFRESH_TOKEN);
        }
    }

    public Map<String, String> logout(CurrentUser currentUser, HttpServletResponse response) {
        if (currentUser != null) {
            usersService.updateUserToken(null, currentUser.id());
        }

        ResponseCookie clearCookie = ResponseCookie.from("refresh_token", "")
            .httpOnly(true)
            .secure(true)
            .path("/")
            .sameSite("None")
            .maxAge(0)
            .build();
        response.addHeader(HttpHeaders.SET_COOKIE, clearCookie.toString());

        ResponseCookie clearUserIdCookie = ResponseCookie.from("userId", "")
            .httpOnly(true)
            .secure(true)
            .path("/")
            .sameSite("None")
            .maxAge(0)
            .build();
        response.addHeader(HttpHeaders.SET_COOKIE, clearUserIdCookie.toString());

        return Map.of("message", "Logout successfully");
    }

    public void activeEmail(String userId, String codeId) {
        usersService.activeEmail(userId, codeId);
    }

    public boolean forgotPassword(String email) {
        if (email == null || email.isBlank()) {
            throw new AppException(ErrorCode.INVALID_EMAIL);
        }
        usersService.findByEmail(email);
        return true;
    }

    public Map<String, String> googleAuth() {
        return Map.of("url", googleOAuthService.getGoogleAuthUrl());
    }

    public Map<String, Object> googleAuthCallback(String code, HttpServletResponse response) {
        // Đổi code lấy access token
        String accessToken = googleOAuthService.exchangeCodeForToken(code);

        // Lấy thông tin user từ Google
        GoogleOAuthService.GoogleUserInfo googleUser = googleOAuthService.getUserInfo(accessToken);

        // Tìm hoặc tạo user mới
        Optional<User> existingUser = usersService.findByEmailOptional(googleUser.email());
        User user;
        if (existingUser.isPresent()) {
            user = existingUser.get();
            // Cập nhật tên và avatar nếu chưa có
            if (user.getAvatar() == null || user.getAvatar().isBlank()) {
                user.setAvatar(googleUser.picture());
            }
            if (user.getName() == null || user.getName().isBlank()) {
                user.setName(googleUser.name());
            }
            user.setIsActive(true);
        } else {
            // Tạo user mới từ Google
            user = User.builder()
                .email(googleUser.email())
                .name(googleUser.name())
                .avatar(googleUser.picture())
                .password(passwordEncoder.encode(java.util.UUID.randomUUID().toString()))
                .role("USER")
                .coin(0)
                .accountType("GOOGLE")
                .isActive(true)
                .books(new ArrayList<>())
                .chapters(new ArrayList<>())
                .likeBooks(new ArrayList<>())
                .createdAt(java.time.Instant.now())
                .updatedAt(java.time.Instant.now())
                .build();
        }

        // Login — sinh JWT tokens
        return login(user, response);
    }

    private Map<String, Object> buildClaims(User user) {
        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("email", user.getEmail());
        claims.put("role", user.getRole());
        claims.put("name", user.getName());
        return claims;
    }

    private void writeRefreshCookie(HttpServletResponse response, String refreshToken) {
        ResponseCookie cookie = ResponseCookie.from("refresh_token", refreshToken)
            .httpOnly(true)
            .secure(true)
            .path("/")
            .sameSite("None")
            .maxAge(parseDuration(refreshExpired))
            .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private Duration parseDuration(String value) {
        if (value == null || value.isBlank()) {
            return Duration.ofDays(100);
        }

        String normalized = value.trim().toLowerCase();
        long amount;
        if (normalized.endsWith("ms")) {
            amount = Long.parseLong(normalized.substring(0, normalized.length() - 2));
            return Duration.ofMillis(amount);
        }
        if (normalized.endsWith("s")) {
            amount = Long.parseLong(normalized.substring(0, normalized.length() - 1));
            return Duration.ofSeconds(amount);
        }
        if (normalized.endsWith("m")) {
            amount = Long.parseLong(normalized.substring(0, normalized.length() - 1));
            return Duration.ofMinutes(amount);
        }
        if (normalized.endsWith("h")) {
            amount = Long.parseLong(normalized.substring(0, normalized.length() - 1));
            return Duration.ofHours(amount);
        }
        if (normalized.endsWith("d")) {
            amount = Long.parseLong(normalized.substring(0, normalized.length() - 1));
            return Duration.ofDays(amount);
        }
        return Duration.ofSeconds(Long.parseLong(normalized));
    }
}
