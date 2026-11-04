package com.ustamnerede.backend.service;

import com.ustamnerede.backend.exception.ApiException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ContentModeratorTest {

    private final ContentModerator moderator = new ContentModerator();

    @Test
    void acceptsNormalComment() {
        assertThatCode(() -> moderator.check("Klasik bir usta, işini temiz yaptı. Teşekkürler!")).doesNotThrowAnyException();
        assertThatCode(() -> moderator.check(null)).doesNotThrowAnyException();
    }

    @Test
    void rejectsLinks() {
        assertThatThrownBy(() -> moderator.check("Daha ucuzu için www.rakip.com adresine bakın"))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void rejectsProfanityAsWholeWord() {
        assertThatThrownBy(() -> moderator.check("Tam bir şerefsiz"))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void rejectsSpamRepetition() {
        assertThatThrownBy(() -> moderator.check("berbaaaaaaaaaaat"))
                .isInstanceOf(ApiException.class);
    }
}
