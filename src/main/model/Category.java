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
@Document("categories")
public class Category {

    @Id
    private String id;

    private String categoryName;
    private String description;

    @Builder.Default
    private List<String> books = new ArrayList<>();

    private Instant createdAt;
    private Instant updatedAt;
}
