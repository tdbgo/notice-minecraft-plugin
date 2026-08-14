package com.playcity.notice;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NoticeFormatterTest {
    @Test
    void returnsMessageWhenPrefixIsEmpty() {
        assertEquals("message", NoticeFormatter.combine("", "message"));
        assertEquals("message", NoticeFormatter.combine(null, "message"));
    }

    @Test
    void insertsOneSpaceAfterVisiblePrefix() {
        assertEquals("&6[Notice]&r message", NoticeFormatter.combine("&6[Notice]&r", "message"));
    }

    @Test
    void doesNotDuplicateWhitespaceBeforeTrailingFormatCode() {
        assertEquals("&6[Notice] &rmessage", NoticeFormatter.combine("&6[Notice] &r", "message"));
    }

    @Test
    void detectsHexCodeAfterWhitespace() {
        assertEquals("[Notice] &#ffaa00message", NoticeFormatter.combine("[Notice] &#ffaa00", "message"));
    }

    @Test
    void detectsBungeeHexCodeAfterWhitespace() {
        assertEquals(
                "[Notice] &x&f&f&a&a&0&0message",
                NoticeFormatter.combine("[Notice] &x&f&f&a&a&0&0", "message")
        );
    }
}
