package com.webtruyen.bespring.service.auth;

import com.webtruyen.bespring.dto.auth.RegisterRequest;
import com.webtruyen.bespring.common.exception.BadRequestException;
import com.webtruyen.bespring.security.CurrentUser;
import com.webtruyen.bespring.security.JwtTokenProvider;
import com.webtruyen.bespring.shared.model.User;
import com.webtruyen.bespring.service.users.UsersService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AuthService {

    private final UsersService usersService;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Value("${app.jwt.refresh-expired:100d}")
    private String refreshExpired;

    public AuthService(UsersService usersService,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider) {
        this.usersService = usersService;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public User validateUser(String usernameOrEmail, String password) {
        User user = usersService.findByEmailOptional(usernameOrEmail)
            .orElseThrow(() -> new BadRequestException("User not exist"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BadRequestException("Username or password invalid");
        }

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new BadRequestException("Account is not active");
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
            throw new BadRequestException("Invalid refresh token");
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
            throw new BadRequestException("Invalid email");
        }
        usersService.findByEmail(email);
        return true;
    }

    public Map<String, String> googleAuth() {
        return Map.of("message", "Google OAuth should be configured with Spring OAuth2 login flow");
    }

    public Map<String, Object> googleAuthCallback() {
        return Map.of("access_token", "not-implemented");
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
