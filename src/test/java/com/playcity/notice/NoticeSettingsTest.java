package com.playcity.notice;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NoticeSettingsTest {
    @Test
    void normalizesNullPrefix() {
        NoticeSettings settings = new NoticeSettings(null, 30, false, false, 10);
        assertEquals("", settings.prefix());
    }

    @Test
    void rejectsInvalidIntervals() {
        assertThrows(IllegalArgumentException.class, () -> new NoticeSettings("", 0, false, false, 10));
        assertThrows(
                IllegalArgumentException.class,
                () -> new NoticeSettings("", NoticeSettings.MAX_INTERVAL_SECONDS + 1, false, false, 10)
        );
        assertThrows(IllegalArgumentException.class, () -> new NoticeSettings("", 30, false, false, -1));
        assertThrows(
                IllegalArgumentException.class,
                () -> new NoticeSettings("", 30, false, false, NoticeSettings.MAX_SYNC_INTERVAL_MINUTES + 1)
        );
    }
}
