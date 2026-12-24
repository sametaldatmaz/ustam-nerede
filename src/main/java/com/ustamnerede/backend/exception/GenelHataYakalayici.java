package com.ustamnerede.backend.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GenelHataYakalayici {

    @ExceptionHandler(ApiHatasi.class)
    public ResponseEntity<HataCevabi> apiHatasi(ApiHatasi ex, HttpServletRequest istek) {
        Map<String, String> fields = ex.getField() == null ? Map.of() : Map.of(ex.getField(), ex.getMessage());
        return cevapHazirla(ex.getStatus(), ex.getMessage(), istek, fields);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<HataCevabi> dogrulamaHatasi(MethodArgumentNotValidException ex, HttpServletRequest istek) {
        Map<String, String> fields = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fields.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        return cevapHazirla(HttpStatus.BAD_REQUEST, "Gönderilen bilgiler geçersiz. Lütfen işaretli alanları kontrol edin.", istek, fields);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<HataCevabi> kuralHatasi(ConstraintViolationException ex, HttpServletRequest istek) {
        return cevapHazirla(HttpStatus.BAD_REQUEST, "Gönderilen bilgiler geçersiz.", istek, Map.of());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<HataCevabi> okunamayanIstek(Exception ex, HttpServletRequest istek) {
        return cevapHazirla(HttpStatus.BAD_REQUEST, "İstek gövdesi veya parametreleri okunamadı. Biçimi kontrol edin.", istek, Map.of());
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<HataCevabi> ayniAndaDegisiklik(ObjectOptimisticLockingFailureException ex, HttpServletRequest istek) {
        return cevapHazirla(HttpStatus.CONFLICT, "Kayıt aynı anda başka bir işlemle güncellendi. Sayfayı yenileyip tekrar deneyin.", istek, Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<HataCevabi> veritabaniKuralHatasi(DataIntegrityViolationException ex, HttpServletRequest istek) {
        log.warn("Veri bütünlüğü ihlali: {}", ex.getMostSpecificCause().getMessage());
        return cevapHazirla(HttpStatus.CONFLICT, "Bu işlem mevcut bir kayıtla çakışıyor.", istek, Map.of());
    }

    @ExceptionHandler({AccessDeniedException.class, AuthorizationDeniedException.class})
    public ResponseEntity<HataCevabi> yetkiHatasi(Exception ex, HttpServletRequest istek) {
        return cevapHazirla(HttpStatus.FORBIDDEN, "Bu işlem için yetkiniz yok.", istek, Map.of());
    }

    @ExceptionHandler({NoResourceFoundException.class})
    public ResponseEntity<HataCevabi> sayfaBulunamadi(Exception ex, HttpServletRequest istek) {
        return cevapHazirla(HttpStatus.NOT_FOUND, "İstenen adres bulunamadı.", istek, Map.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<HataCevabi> yanlisMetot(HttpRequestMethodNotSupportedException ex, HttpServletRequest istek) {
        return cevapHazirla(HttpStatus.METHOD_NOT_ALLOWED, "Bu adres bu HTTP yöntemini desteklemiyor.", istek, Map.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<HataCevabi> beklenmeyenHata(Exception ex, HttpServletRequest istek) {
        log.error("Beklenmeyen hata: {} {}", istek.getMethod(), istek.getRequestURI(), ex);
        return cevapHazirla(HttpStatus.INTERNAL_SERVER_ERROR, "Sunucuda beklenmeyen bir hata oluştu.", istek, Map.of());
    }

    private ResponseEntity<HataCevabi> cevapHazirla(HttpStatus durum, String mesaj, HttpServletRequest istek,
                                                Map<String, String> fields) {
        HataCevabi body = new HataCevabi(durum.value(), durum.getReasonPhrase(), mesaj,
                istek.getRequestURI(), Instant.now(), fields);
        return ResponseEntity.status(durum).body(body);
    }
}
