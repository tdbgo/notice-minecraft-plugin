package com.playcity.notice;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NoticeLanguageTest {
    @Test
    void acceptsDocumentedIdsAndCommonAliases() {
        assertEquals(NoticeLanguage.KOREAN, NoticeLanguage.parse(null));
        assertEquals(NoticeLanguage.KOREAN, NoticeLanguage.parse("ko"));
        assertEquals(NoticeLanguage.KOREAN, NoticeLanguage.parse("ko_KR"));
        assertEquals(NoticeLanguage.ENGLISH, NoticeLanguage.parse("en"));
        assertEquals(NoticeLanguage.ENGLISH, NoticeLanguage.parse("EN-us"));
        assertEquals(NoticeLanguage.CHINESE_SIMPLIFIED, NoticeLanguage.parse("zh_CN"));
        assertEquals(NoticeLanguage.CHINESE_SIMPLIFIED, NoticeLanguage.parse("简体中文"));
        assertEquals(NoticeLanguage.JAPANESE, NoticeLanguage.parse("ja-JP"));
        assertEquals(NoticeLanguage.JAPANESE, NoticeLanguage.parse("日本語"));
        assertEquals(NoticeLanguage.FRENCH, NoticeLanguage.parse("fr-CA"));
        assertEquals(NoticeLanguage.FRENCH, NoticeLanguage.parse("français"));
    }

    @Test
    void rejectsUnsupportedLanguage() {
        assertThrows(IllegalArgumentException.class, () -> NoticeLanguage.parse("de"));
    }
}
