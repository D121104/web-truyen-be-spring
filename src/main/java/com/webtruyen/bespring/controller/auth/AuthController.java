package com.webtruyen.bespring.controller.auth;

import com.webtruyen.bespring.dto.auth.ActiveEmailRequest;
import com.webtruyen.bespring.dto.auth.ForgotPasswordRequest;
import com.webtruyen.bespring.dto.auth.LoginRequest;
import com.webtruyen.bespring.dto.auth.RegisterRequest;
import com.webtruyen.bespring.common.exception.AppException;
import com.webtruyen.bespring.common.exception.ErrorCode;
import com.webtruyen.bespring.common.response.ApiResponse;
import com.webtruyen.bespring.security.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.webtruyen.bespring.service.auth.AuthService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    @org.springframework.beans.factory.annotation.Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    @PostMapping("/login")
    public ApiResponse<Object> handleLogin(@Valid @RequestBody LoginRequest loginRequest, HttpServletResponse response) {
        String username = loginRequest.getEmail();
        if (username == null || username.isBlank()) {
            username = loginRequest.getUsername();
        }
        if (username == null || username.isBlank()) {
            throw new AppException(ErrorCode.EMAIL_REQUIRED);
        }

        var user = authService.validateUser(username, loginRequest.getPassword());
        return ApiResponse.<Object>builder()
                .message("Đăng nhập thành công")
                .data(authService.login(user, response))
                .build();
    }

    @GetMapping("/profile")
    public ApiResponse<Object> getProfile(@AuthenticationPrincipal CurrentUser currentUser) {
        return ApiResponse.<Object>builder()
                .message("Lấy thông tin cá nhân thành công")
                .data(authService.getProfile(currentUser))
                .build();
    }

    @PostMapping("/register")
    public ApiResponse<Object> register(@Valid @RequestBody RegisterRequest registerRequest) {
        return ApiResponse.<Object>builder()
                .code(201)
                .message("Đăng ký thành công")
                .data(authService.register(registerRequest))
                .build();
    }

    @GetMapping("/google")
    public ApiResponse<Object> googleAuth() {
        return ApiResponse.<Object>builder()
                .message("Lấy URL đăng nhập Google thành công")
                .data(authService.googleAuth())
                .build();
    }

    @GetMapping("/google/callback")
    public ResponseEntity<Void> googleAuthRedirect(@RequestParam("code") String code,
                                                    HttpServletResponse servletResponse) {
        var loginData = authService.googleAuthCallback(code, servletResponse);
        String accessToken = String.valueOf(loginData.get("access_token"));
        String frontendRedirect = frontendUrl + "/auth/google?token=" + accessToken;
        return ResponseEntity.status(HttpStatus.FOUND)
            .header("Location", frontendRedirect)
            .build();
    }

    @GetMapping("/refresh")
    public ApiResponse<Object> handleRefresh(HttpServletRequest request, HttpServletResponse response) {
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
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }

        return ApiResponse.<Object>builder()
                .message("Làm mới token thành công")
                .data(authService.generateNewToken(refreshToken, response))
                .build();
    }

    @PostMapping("/logout")
    public ApiResponse<Object> handleLogout(@AuthenticationPrincipal CurrentUser currentUser, HttpServletResponse response) {
        return ApiResponse.<Object>builder()
                .message("Đăng xuất thành công")
                .data(authService.logout(currentUser, response))
                .build();
    }

    @PostMapping("/active-email")
    public ApiResponse<Void> activeEmail(@Valid @RequestBody ActiveEmailRequest request) {
        authService.activeEmail(request.getId(), request.getCodeId());
        return ApiResponse.<Void>builder()
                .message("Kích hoạt email thành công")
                .build();
    }

    @PostMapping("/forgot-password")
    public ApiResponse<Object> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return ApiResponse.<Object>builder()
                .message("Gửi yêu cầu đặt lại mật khẩu thành công")
                .data(authService.forgotPassword(request.getEmail()))
                .build();
    }
}