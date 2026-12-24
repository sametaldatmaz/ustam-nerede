package com.ustamnerede.backend.service;

import com.ustamnerede.backend.exception.ApiHatasi;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

@Component
public class IcerikDenetleyici {

    private static final Locale TR = Locale.forLanguageTag("tr");
    private static final Pattern LINK = Pattern.compile("(https?://|www\\.|\\b[a-z0-9-]+\\.(com|net|org|tr)\\b)",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern REPEATED_CHAR = Pattern.compile("(.)\\1{7,}");
    private static final Set<String> BLOCKED_WORDS = Set.of(
            "amk", "aq", "orospu", "piç", "siktir", "sikerim", "yarrak", "göt", "pezevenk", "ibne", "kahpe", "şerefsiz");

    public void kontrolEt(String yorumMetni) {
        if (yorumMetni == null || yorumMetni.isBlank()) {
            return;
        }
        if (LINK.matcher(yorumMetni).find()) {
            throw ApiHatasi.gecersizIstek("comment", "Yorumlara bağlantı veya web adresi eklenemez.");
        }
        if (REPEATED_CHAR.matcher(yorumMetni).find()) {
            throw ApiHatasi.gecersizIstek("comment", "Yorum anlamsız tekrar içeriyor.");
        }
        String lower = yorumMetni.toLowerCase(TR);
        boolean blocked = Arrays.stream(lower.split("[^\\p{L}]+")).anyMatch(BLOCKED_WORDS::contains);
        if (blocked) {
            throw ApiHatasi.gecersizIstek("comment", "Yorum uygunsuz ifade içeriyor. Lütfen saygılı bir dil kullanın.");
        }
    }
}
