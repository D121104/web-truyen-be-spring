package com.webtruyen.bespring.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/health", "/", "/actuator/**").permitAll()
                .requestMatchers(
                    "/auth/login",
                    "/auth/register",
                    "/auth/google",
                    "/auth/google/callback",
                    "/auth/refresh",
                    "/auth/logout",
                    "/auth/active-email",
                    "/auth/forgot-password"
                ).permitAll()
                .requestMatchers("/users/password/forgot-password").permitAll()
                // Public read-only content
                .requestMatchers(HttpMethod.GET, "/books/**", "/categories/**", "/comments/**",
                        "/translator.groups/**", "/chapters/**").permitAll()
                // [SEC] POST /books & company: khóa lại — chỉ admin mới tạo được nội dung
                .requestMatchers(HttpMethod.POST, "/otps", "/image/upload", "/chapters/buy").permitAll()
                // payOS callback (return URL) — phải public vì payOS redirect browser và
                .requestMatchers("/payment/check/**").permitAll()
                // [SEC] Admin-only: CRUD giao dịch (xem tất cả, sửa, xóa)
                .requestMatchers(HttpMethod.GET, "/payment").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/payment/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/payment/**").hasRole("ADMIN")
                // Tất cả request còn lại yêu cầu đăng nhập
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
