package com.ustamnerede.backend.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ApiHatasi extends RuntimeException {

    private final HttpStatus status;
    private final String field;

    public ApiHatasi(HttpStatus durum, String mesaj) {
        this(durum, mesaj, null);
    }

    public ApiHatasi(HttpStatus durum, String mesaj, String field) {
        super(mesaj);
        this.status = durum;
        this.field = field;
    }

    public static ApiHatasi gecersizIstek(String mesaj) {
        return new ApiHatasi(HttpStatus.BAD_REQUEST, mesaj);
    }

    public static ApiHatasi gecersizIstek(String field, String mesaj) {
        return new ApiHatasi(HttpStatus.BAD_REQUEST, mesaj, field);
    }

    public static ApiHatasi girisGerekli(String mesaj) {
        return new ApiHatasi(HttpStatus.UNAUTHORIZED, mesaj);
    }

    public static ApiHatasi yetkiYok(String mesaj) {
        return new ApiHatasi(HttpStatus.FORBIDDEN, mesaj);
    }

    public static ApiHatasi bulunamadi(String mesaj) {
        return new ApiHatasi(HttpStatus.NOT_FOUND, mesaj);
    }

    public static ApiHatasi cakisma(String mesaj) {
        return new ApiHatasi(HttpStatus.CONFLICT, mesaj);
    }

    public static ApiHatasi cakisma(String field, String mesaj) {
        return new ApiHatasi(HttpStatus.CONFLICT, mesaj, field);
    }
}
