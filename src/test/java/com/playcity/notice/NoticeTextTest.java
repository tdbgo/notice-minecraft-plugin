package com.playcity.notice;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NoticeTextTest {
    @Test
    void parsesCompactHexColors() {
        assertEquals("§x§f§f§0§0§0§0red", NoticeText.render("", "&#ff0000red"));
    }

    @Test
    void parsesRepeatedLegacyHexColors() {
        assertEquals("§x§0§0§f§f§0§0green", NoticeText.render("", "&x&0&0&f&f&0&0green"));
    }

    @Test
    void parsesLegacyFormattingAndCombinesPrefix() {
        assertEquals("§6[Notice]§r §aHello", NoticeText.render("&6[Notice]&r", "&aHello"));
    }
}
