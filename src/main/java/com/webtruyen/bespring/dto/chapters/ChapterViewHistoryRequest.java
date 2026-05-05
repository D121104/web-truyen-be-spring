package com.webtruyen.bespring.dto.chapters;

import lombok.Data;

import java.time.Instant;

@Data
public class ChapterViewHistoryRequest {
    private Instant date;
    private Integer views;
}
