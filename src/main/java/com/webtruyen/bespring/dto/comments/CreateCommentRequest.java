package com.webtruyen.bespring.dto.comments;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateCommentRequest {
    @NotBlank
    private String bookId;

    @NotBlank
    private String content;

    private String parentId;
}
