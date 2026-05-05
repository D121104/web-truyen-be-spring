package com.webtruyen.bespring.dto.chapters;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CreateChapterRequest {

    @NotBlank
    private String chapterNumber;

    @NotBlank
    private String chapterTitle;

    @NotNull
    private Integer price;

    @NotBlank
    private String status;

    @NotNull
    private List<String> images;

    private List<String> users;
    private List<ChapterViewHistoryRequest> viewsHistory;
}
