package com.webtruyen.bespring.dto.otps;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateOtpRequest {
    @NotBlank
    @Email
    private String email;
}
