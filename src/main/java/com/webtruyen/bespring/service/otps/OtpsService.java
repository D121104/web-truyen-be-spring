package com.webtruyen.bespring.service.otps;

import com.webtruyen.bespring.common.exception.BadRequestException;
import com.webtruyen.bespring.dto.otps.CreateOtpRequest;
import com.webtruyen.bespring.shared.model.OtpToken;
import com.webtruyen.bespring.repository.OtpTokenRepository;
import com.webtruyen.bespring.service.users.UsersService;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class OtpsService {

    private final OtpTokenRepository otpTokenRepository;
    private final UsersService usersService;
    private final JavaMailSender mailSender;
    private final SecureRandom secureRandom = new SecureRandom();

    public OtpsService(OtpTokenRepository otpTokenRepository,
                       UsersService usersService,
                       JavaMailSender mailSender) {
        this.otpTokenRepository = otpTokenRepository;
        this.usersService = usersService;
        this.mailSender = mailSender;
    }

    public OtpToken create(CreateOtpRequest request) {
        usersService.findByEmail(request.getEmail());

        otpTokenRepository.findByEmail(request.getEmail()).ifPresent(existing -> {
            throw new BadRequestException("Otp already exist");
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
        String link = "http://localhost:8080/api/users/password/forgot-password?token=" + token;

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo(request.getEmail());
        mail.setSubject("Lấy lại mật khẩu");
        mail.setText("Vui lòng truy cập link sau để lấy lại mật khẩu: " + link);
        mailSender.send(mail);

        return saved;
    }

    public OtpToken checkToken(String token) {
        return otpTokenRepository.findByToken(token)
            .orElseThrow(() -> new BadRequestException("Token not found"));
    }

    public void remove(String token) {
        otpTokenRepository.findByToken(token).ifPresent(otpTokenRepository::delete);
    }
}
