package com.webtruyen.bespring.shared.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document("chapters")
public class Chapter {

    @Id
    private String id;

    private String chapterNumber;

    @Builder.Default
    private String chapterTitle = "";

    private Integer price;
    private String status;

    @Builder.Default
    private Integer views = 0;

    @Builder.Default
    private List<String> users = new ArrayList<>();

    private String book;

    @Builder.Default
    private List<String> images = new ArrayList<>();

    @Builder.Default
    private List<ChapterViewHistory> viewsHistory = new ArrayList<>();

    private Instant createdAt;
    private Instant updatedAt;
}
