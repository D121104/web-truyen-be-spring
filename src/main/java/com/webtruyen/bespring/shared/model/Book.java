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
@Document("books")
public class Book {

    @Id
    private String id;

    private String bookTitle;
    private String description;
    private String imgUrl;

    @Builder.Default
    private Integer view = 0;

    private String author;
    private String status;

    private String comments;

    @Builder.Default
    private List<String> categories = new ArrayList<>();

    @Builder.Default
    private List<String> chapters = new ArrayList<>();

    @Builder.Default
    private List<String> users = new ArrayList<>();

    private String translatorGroup;

    @Builder.Default
    private List<String> likes = new ArrayList<>();

    private Instant createdAt;
    private Instant updatedAt;
}
