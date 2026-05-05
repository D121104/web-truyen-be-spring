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
@Document("payments")
public class Payment {

    @Id
    private String id;

    private String userId;
    private int orderCode;
    private int amount;
    private String description;

    @Builder.Default
    private String status = "PENDING";

    private String payosTransactionId;
    private String checkoutUrl;

    private Instant createdAt;
    private Instant updatedAt;
}
