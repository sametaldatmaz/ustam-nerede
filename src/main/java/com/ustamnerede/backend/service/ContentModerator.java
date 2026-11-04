package com.ustamnerede.backend.service;

import com.ustamnerede.backend.exception.ApiException;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Değerlendirme yorumları için basit içerik denetimi: bağlantı/reklam, anlamsız tekrar
 * ve küfür içeren yorumları reddeder. Kelimeler bütün kelime olarak eşleşir
 * ("klasik" kelimesi engellenmez).
 */
@Component
public class ContentModerator {

    private static final Locale TR = Locale.forLanguageTag("tr");
    private static final Pattern LINK = Pattern.compile("(https?://|www\\.|\\b[a-z0-9-]+\\.(com|net|org|tr)\\b)",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern REPEATED_CHAR = Pattern.compile("(.)\\1{7,}");
    private static final Set<String> BLOCKED_WORDS = Set.of(
            "amk", "aq", "orospu", "piç", "siktir", "sikerim", "yarrak", "göt", "pezevenk", "ibne", "kahpe", "şerefsiz");

    public void check(String comment) {
        if (comment == null || comment.isBlank()) {
            return;
        }
        if (LINK.matcher(comment).find()) {
            throw ApiException.badRequest("comment", "Yorumlara bağlantı veya web adresi eklenemez.");
        }
        if (REPEATED_CHAR.matcher(comment).find()) {
            throw ApiException.badRequest("comment", "Yorum anlamsız tekrar içeriyor.");
        }
        String lower = comment.toLowerCase(TR);
        boolean blocked = Arrays.stream(lower.split("[^\\p{L}]+")).anyMatch(BLOCKED_WORDS::contains);
        if (blocked) {
            throw ApiException.badRequest("comment", "Yorum uygunsuz ifade içeriyor. Lütfen saygılı bir dil kullanın.");
        }
    }
}
