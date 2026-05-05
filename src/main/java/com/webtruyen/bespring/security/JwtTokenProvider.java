package com.webtruyen.bespring.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Component
public class JwtTokenProvider {

    @Value("${app.jwt.secret}")
    private String accessSecret;

    @Value("${app.jwt.refresh-secret}")
    private String refreshSecret;

    @Value("${app.jwt.access-expired:100d}")
    private String accessExpired;

    @Value("${app.jwt.refresh-expired:100d}")
    private String refreshExpired;

    public String generateAccessToken(Map<String, Object> claims, String subject) {
        Instant now = Instant.now();
        return Jwts.builder()
            .claims(claims)
            .subject(subject)
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusMillis(parseDurationMillis(accessExpired))))
            .signWith(getAccessSecretKey())
            .compact();
    }

    public String generateRefreshToken(Map<String, Object> claims, String subject) {
        Instant now = Instant.now();
        return Jwts.builder()
            .claims(claims)
            .subject(subject)
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusMillis(parseDurationMillis(refreshExpired))))
            .signWith(getRefreshSecretKey())
            .compact();
    }

    public Claims parseAccessToken(String token) {
        return Jwts.parser()
            .verifyWith(getAccessSecretKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    public Claims parseRefreshToken(String token) {
        return Jwts.parser()
            .verifyWith(getRefreshSecretKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    public boolean isAccessTokenValid(String token) {
        try {
            parseAccessToken(token);
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    private SecretKey getAccessSecretKey() {
        return buildSecretKey(accessSecret);
    }

    private SecretKey getRefreshSecretKey() {
        return buildSecretKey(refreshSecret);
    }

    private SecretKey buildSecretKey(String rawSecret) {
        byte[] keyBytes;
        try {
            keyBytes = Decoders.BASE64.decode(rawSecret);
        } catch (Exception ignored) {
            keyBytes = rawSecret.getBytes(StandardCharsets.UTF_8);
        }

        if (keyBytes.length < 32) {
            byte[] padded = new byte[32];
            System.arraycopy(keyBytes, 0, padded, 0, Math.min(keyBytes.length, 32));
            keyBytes = padded;
        }

        return Keys.hmacShaKeyFor(keyBytes);
    }

    private long parseDurationMillis(String value) {
        if (value == null || value.isBlank()) {
            return 100L * 24 * 60 * 60 * 1000;
        }

        String normalized = value.trim().toLowerCase();
        long unitMillis = 1000L;

        if (normalized.endsWith("ms")) {
            unitMillis = 1L;
            normalized = normalized.substring(0, normalized.length() - 2);
        } else if (normalized.endsWith("s")) {
            unitMillis = 1000L;
            normalized = normalized.substring(0, normalized.length() - 1);
        } else if (normalized.endsWith("m")) {
            unitMillis = 60_000L;
            normalized = normalized.substring(0, normalized.length() - 1);
        } else if (normalized.endsWith("h")) {
            unitMillis = 3_600_000L;
            normalized = normalized.substring(0, normalized.length() - 1);
        } else if (normalized.endsWith("d")) {
            unitMillis = 86_400_000L;
            normalized = normalized.substring(0, normalized.length() - 1);
        }

        return Long.parseLong(normalized) * unitMillis;
    }
}
