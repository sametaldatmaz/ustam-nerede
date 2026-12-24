package com.ustamnerede.backend.service;

import com.ustamnerede.backend.exception.ApiHatasi;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ContentModeratorTest {

    private final IcerikDenetleyici moderator = new IcerikDenetleyici();

    @Test
    void acceptsNormalComment() {
        assertThatCode(() -> moderator.kontrolEt("Klasik bir usta, işini temiz yaptı. Teşekkürler!")).doesNotThrowAnyException();
        assertThatCode(() -> moderator.kontrolEt(null)).doesNotThrowAnyException();
    }

    @Test
    void rejectsLinks() {
        assertThatThrownBy(() -> moderator.kontrolEt("Daha ucuzu için www.rakip.com adresine bakın"))
                .isInstanceOf(ApiHatasi.class);
    }

    @Test
    void rejectsProfanityAsWholeWord() {
        assertThatThrownBy(() -> moderator.kontrolEt("Tam bir şerefsiz"))
                .isInstanceOf(ApiHatasi.class);
    }

    @Test
    void rejectsSpamRepetition() {
        assertThatThrownBy(() -> moderator.kontrolEt("berbaaaaaaaaaaat"))
                .isInstanceOf(ApiHatasi.class);
    }
}
