package com.webtruyen.bespring.dto.users;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChangePasswordRequest {
    @NotBlank
    private String password;

    @NotBlank
    private String newPassword;
}
