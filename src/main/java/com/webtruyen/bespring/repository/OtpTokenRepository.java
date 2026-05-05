package com.webtruyen.bespring.repository;

import com.webtruyen.bespring.shared.model.OtpToken;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface OtpTokenRepository extends MongoRepository<OtpToken, String> {
    Optional<OtpToken> findByToken(String token);
    Optional<OtpToken> findByEmail(String email);
}
