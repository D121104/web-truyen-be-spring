package com.webtruyen.bespring.security;

public record CurrentUser(String id, String email, String role, String name) {
}
