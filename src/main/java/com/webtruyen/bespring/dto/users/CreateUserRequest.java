package com.webtruyen.bespring.dto.users;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class CreateUserRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email is invalid")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    private Integer coin;
    private String avatar;
    private String accountType;
    private Boolean isActive;
    private String refreshToken;
    private String codeId;
    private String role;

    private List<String> books;
    private List<String> chapters;
}
