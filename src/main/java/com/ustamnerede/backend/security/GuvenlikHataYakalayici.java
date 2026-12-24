package com.ustamnerede.backend.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Component
public class GuvenlikHataYakalayici implements AuthenticationEntryPoint, AccessDeniedHandler {

    @Override
    public void commence(HttpServletRequest istek, HttpServletResponse response, AuthenticationException ex)
            throws IOException {
        String mesaj = istek.getHeader("Authorization") == null
                ? "Bu işlem için giriş yapmanız gerekiyor."
                : "Oturumunuzun süresi dolmuş veya geçersiz. Lütfen tekrar giriş yapın.";
        cevapYaz(response, istek, HttpStatus.UNAUTHORIZED, mesaj);
    }

    @Override
    public void handle(HttpServletRequest istek, HttpServletResponse response, AccessDeniedException ex)
            throws IOException {
        cevapYaz(response, istek, HttpStatus.FORBIDDEN, "Bu işlem için yetkiniz yok.");
    }

    private void cevapYaz(HttpServletResponse response, HttpServletRequest istek, HttpStatus durum, String mesaj)
            throws IOException {
        response.setStatus(durum.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"status\":%d,\"error\":\"%s\",\"message\":\"%s\",\"path\":\"%s\",\"timestamp\":\"%s\",\"fieldErrors\":{}}"
                .formatted(durum.value(), durum.getReasonPhrase(), kacisYap(mesaj), kacisYap(istek.getRequestURI()), Instant.now()));
    }

    private static String kacisYap(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
