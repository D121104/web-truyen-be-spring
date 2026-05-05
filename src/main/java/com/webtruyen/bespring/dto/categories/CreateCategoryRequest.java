package com.webtruyen.bespring.dto.categories;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateCategoryRequest {
    @NotBlank
    private String categoryName;

    @NotBlank
    private String description;
}
