package com.webtruyen.bespring.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ActiveEmailRequest {
    @NotBlank
    private String id;

    @NotBlank
    private String codeId;
}
