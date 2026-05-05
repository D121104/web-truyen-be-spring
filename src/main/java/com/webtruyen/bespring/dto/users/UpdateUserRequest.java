package com.webtruyen.bespring.dto.users;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class UpdateUserRequest {

    @NotBlank(message = "ID is required")
    private String id;

    private String name;
    private String email;
    private Integer coin;
    private String avatar;
    private List<String> books;
    private List<String> chapters;
    private String role;
}
