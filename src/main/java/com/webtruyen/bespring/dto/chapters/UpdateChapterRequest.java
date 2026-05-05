package com.webtruyen.bespring.dto.chapters;

import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
public class UpdateChapterRequest {
    private String id;
    private String chapterNumber;
    private String chapterTitle;
    private String book;
    private Integer price;
    private String status;
    private Integer views;
    private List<String> users;
    private List<String> images;
    private List<ChapterViewHistoryRequest> viewsHistory;
    private Instant createdAt;
    private Instant updatedAt;
}
