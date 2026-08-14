package com.playcity.notice;

import java.util.List;
import java.util.Locale;

public enum NoticeLanguage {
    KOREAN("ko"),
    ENGLISH("en"),
    CHINESE_SIMPLIFIED("zh-cn"),
    JAPANESE("ja"),
    FRENCH("fr");

    private final String id;

    NoticeLanguage(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static NoticeLanguage parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return KOREAN;
        }
        return switch (raw.trim().toLowerCase(Locale.ROOT).replace('_', '-')) {
            case "ko", "ko-kr", "korean", "한국어" -> KOREAN;
            case "en", "en-us", "en-gb", "english" -> ENGLISH;
            case "zh", "zh-cn", "zh-hans", "chinese", "simplified-chinese", "简体中文" ->
                    CHINESE_SIMPLIFIED;
            case "ja", "ja-jp", "japanese", "日本語" -> JAPANESE;
            case "fr", "fr-fr", "fr-ca", "french", "français", "francais" -> FRENCH;
            default -> throw new IllegalArgumentException(
                    "language 값은 " + String.join(" 또는 ", supportedIds()) + " 중 하나여야 합니다."
            );
        };
    }

    public static List<String> supportedIds() {
        return List.of(KOREAN.id, ENGLISH.id, CHINESE_SIMPLIFIED.id, JAPANESE.id, FRENCH.id);
    }
}
