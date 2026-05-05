package com.webtruyen.bespring.shared.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document("otps")
public class OtpToken {

    @Id
    private String id;

    private String email;
    private String token;

    @Indexed(expireAfterSeconds = 0)
    private Instant expiredAt;

    private Instant createdAt;
    private Instant updatedAt;
}
