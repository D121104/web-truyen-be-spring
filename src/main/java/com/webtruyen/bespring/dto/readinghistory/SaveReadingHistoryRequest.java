package com.webtruyen.bespring.dto.readinghistory;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SaveReadingHistoryRequest {
    @NotBlank
    private String userId;

    @NotBlank
    private String bookId;

    @NotBlank
    private String chapterId;

    private Long time;
}
