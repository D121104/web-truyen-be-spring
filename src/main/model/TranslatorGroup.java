package com.webtruyen.bespring.shared.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document("translatorGroups")
public class TranslatorGroup {

    @Id
    private String id;

    @Indexed(unique = true)
    private String groupName;
    private String groupDescription;
    private String groupImgUrl;
    private String owner;
    private String groupStatus;

    @Builder.Default
    private List<String> users = new ArrayList<>();

    @Builder.Default
    private List<String> books = new ArrayList<>();

    private Instant createdAt;
    private Instant updatedAt;
}
