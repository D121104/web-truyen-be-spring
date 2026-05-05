package com.webtruyen.bespring.controller.auth;

import com.webtruyen.bespring.dto.auth.ActiveEmailRequest;
import com.webtruyen.bespring.dto.auth.ForgotPasswordRequest;
import com.webtruyen.bespring.dto.auth.LoginRequest;
import com.webtruyen.bespring.dto.auth.RegisterRequest;
import com.webtruyen.bespring.common.exception.BadRequestException;
import com.webtruyen.bespring.common.response.ApiResponse;
import com.webtruyen.bespring.security.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.webtruyen.bespring.service.auth.AuthService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse handleLogin(@Valid @RequestBody LoginRequest loginRequest, HttpServletResponse response) {
        String username = loginRequest.getEmail();
        if (username == null || username.isBlank()) {
            username = loginRequest.getUsername();
        }
        if (username == null || username.isBlank()) {
            throw new BadRequestException("Email is required");
        }

        var user = authService.validateUser(username, loginRequest.getPassword());
        return ApiResponse.ok(authService.login(user, response));
    }

    @GetMapping("/profile")
    public ApiResponse getProfile(@AuthenticationPrincipal CurrentUser currentUser) {
        return ApiResponse.ok(authService.getProfile(currentUser));
    }

    @PostMapping("/register")
    public ApiResponse register(@Valid @RequestBody RegisterRequest registerRequest) {
        return ApiResponse.ok(authService.register(registerRequest));
    }

    @GetMapping("/google")
    public ApiResponse googleAuth() {
        return ApiResponse.ok(authService.googleAuth());
    }

    @GetMapping("/google/callback")
    public ResponseEntity<Void> googleAuthRedirect() {
        return ResponseEntity.status(HttpStatus.FOUND)
            .header("Location", "http://localhost:3000/auth/google?token=not-implemented")
            .build();
    }

    @GetMapping("/refresh")
    public ApiResponse handleRefresh(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = null;
        if (request.getCookies() != null) {
            for (var cookie : request.getCookies()) {
                if ("refresh_token".equals(cookie.getName())) {
                    refreshToken = cookie.getValue();
                    break;
                }
            }
        }

        if (refreshToken == null || refreshToken.isBlank()) {
            throw new BadRequestException("Token không hợp lệ!");
        }

        return ApiResponse.ok(authService.generateNewToken(refreshToken, response));
    }

    @PostMapping("/logout")
    public ApiResponse handleLogout(@AuthenticationPrincipal CurrentUser currentUser, HttpServletResponse response) {
        return ApiResponse.ok(authService.logout(currentUser, response));
    }

    @PostMapping("/active-email")
    public ApiResponse activeEmail(@Valid @RequestBody ActiveEmailRequest request) {
        authService.activeEmail(request.getId(), request.getCodeId());
        return ApiResponse.ok("Active email successfully", null);
    }

    @PostMapping("/forgot-password")
    public ApiResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return ApiResponse.ok(authService.forgotPassword(request.getEmail()));
    }
}