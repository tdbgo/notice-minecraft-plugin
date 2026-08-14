package com.playcity.notice;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NoticeEntryTest {
    @Test
    void normalizesBlankPrefixOverride() {
        NoticeEntry entry = new NoticeEntry("message", "   ");
        assertNull(entry.prefixOverride());
        assertEquals("default", entry.effectivePrefix("default"));
    }

    @Test
    void usesExplicitPrefixOverride() {
        NoticeEntry entry = new NoticeEntry("message", "[custom]");
        assertEquals("[custom]", entry.effectivePrefix("[default]"));
    }

    @Test
    void rejectsBlankAndOversizedMessages() {
        assertThrows(IllegalArgumentException.class, () -> new NoticeEntry("  ", null));
        assertThrows(
                IllegalArgumentException.class,
                () -> new NoticeEntry("x".repeat(NoticeEntry.MAX_MESSAGE_LENGTH + 1), null)
        );
    }

    @Test
    void rejectsOversizedPrefix() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new NoticeEntry("message", "x".repeat(NoticeEntry.MAX_PREFIX_LENGTH + 1))
        );
    }
}
