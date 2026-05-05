package com.webtruyen.bespring.shared.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document("comments")
public class Comment {

    @Id
    private String id;

    private String user;
    private String content;
    private String book;

    @Builder.Default
    private Integer left = 0;

    @Builder.Default
    private Integer right = 0;

    private String parentId;

    private Instant createdAt;
    private Instant updatedAt;
}
