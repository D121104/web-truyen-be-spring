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
@Document("users")
public class User {

    @Id
    private String id;

    private String name;

    @Indexed(unique = true)
    private String email;

    private String password;

    @Builder.Default
    private String role = "USER";

    @Builder.Default
    private Integer coin = 0;

    private String avatar;

    @Builder.Default
    private String accountType = "LOCAL";

    @Builder.Default
    private Boolean isActive = false;

    private String refreshToken;
    private String codeId;
    private Instant codeExpiredAt;

    @Builder.Default
    private List<String> books = new ArrayList<>();

    @Builder.Default
    private List<String> chapters = new ArrayList<>();

    @Builder.Default
    private List<String> likeBooks = new ArrayList<>();

    private Instant createdAt;
    private Instant updatedAt;
}
