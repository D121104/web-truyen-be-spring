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
@Document("buyHistories")
public class BuyHistory {

    @Id
    private String id;

    private String note;
    private String chapter;

    @Builder.Default
    private List<String> user = new ArrayList<>();

    private Instant createdAt;
    private Instant updatedAt;
}
