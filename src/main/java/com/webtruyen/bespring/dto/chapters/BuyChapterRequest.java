package com.webtruyen.bespring.dto.chapters;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BuyChapterRequest {
    @NotBlank
    private String chapterId;

    @NotBlank
    private String userId;
}
