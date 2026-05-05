package com.webtruyen.bespring.service.otps;

import com.webtruyen.bespring.common.exception.AppException;
import com.webtruyen.bespring.common.exception.ErrorCode;
import com.webtruyen.bespring.dto.otps.CreateOtpRequest;
import com.webtruyen.bespring.shared.model.OtpToken;
import com.webtruyen.bespring.repository.OtpTokenRepository;
import com.webtruyen.bespring.service.users.UsersService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class OtpsService {

    private final OtpTokenRepository otpTokenRepository;
    private final UsersService usersService;
    private final JavaMailSender mailSender;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.backend-url:http://localhost:8080}")
    private String backendUrl;

    public OtpToken create(CreateOtpRequest request) {
        usersService.findByEmail(request.getEmail());

        otpTokenRepository.findByEmail(request.getEmail()).ifPresent(existing -> {
            throw new AppException(ErrorCode.OTP_ALREADY_EXISTS);
        });

        String token = String.valueOf(secureRandom.nextInt(Integer.MAX_VALUE));

        OtpToken otpToken = OtpToken.builder()
            .email(request.getEmail())
            .token(token)
            .expiredAt(Instant.now().plus(10, ChronoUnit.MINUTES))
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();

        OtpToken saved = otpTokenRepository.save(otpToken);
        String link = backendUrl + "/api/users/password/forgot-password?token=" + token;

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo(request.getEmail());
        mail.setSubject("Lấy lại mật khẩu");
        mail.setText("Vui lòng truy cập link sau để lấy lại mật khẩu: " + link);
        mailSender.send(mail);

        return saved;
    }

    public OtpToken checkToken(String token) {
        OtpToken otp = otpTokenRepository.findByToken(token)
            .orElseThrow(() -> new AppException(ErrorCode.TOKEN_INVALID));
        if (otp.getExpiredAt() != null && otp.getExpiredAt().isBefore(Instant.now())) {
            otpTokenRepository.delete(otp);
            throw new AppException(ErrorCode.CODE_EXPIRED);
        }
        return otp;
    }

    public void remove(String token) {
        otpTokenRepository.findByToken(token).ifPresent(otpTokenRepository::delete);
    }
}
