package com.playcity.notice;

import java.util.Objects;

public record NoticeEntry(String message, String prefixOverride) {
    public static final int MAX_MESSAGE_LENGTH = 4096;
    public static final int MAX_PREFIX_LENGTH = 256;

    public NoticeEntry {
        message = requireValidMessage(message);
        prefixOverride = normalizePrefixOverride(prefixOverride);
    }

    public String effectivePrefix(String defaultPrefix) {
        if (prefixOverride == null || prefixOverride.isBlank()) {
            return defaultPrefix == null ? "" : defaultPrefix;
        }
        return prefixOverride;
    }

    public static String requireValidMessage(String message) {
        Objects.requireNonNull(message, "message");
        if (message.isBlank()) {
            throw new IllegalArgumentException("공지 문구는 비어 있을 수 없습니다.");
        }
        if (message.length() > MAX_MESSAGE_LENGTH) {
            throw new IllegalArgumentException("공지 문구는 " + MAX_MESSAGE_LENGTH + "자를 초과할 수 없습니다.");
        }
        return message;
    }

    public static String normalizePrefixOverride(String prefixOverride) {
        if (prefixOverride == null || prefixOverride.isBlank()) {
            return null;
        }
        if (prefixOverride.length() > MAX_PREFIX_LENGTH) {
            throw new IllegalArgumentException("prefix는 " + MAX_PREFIX_LENGTH + "자를 초과할 수 없습니다.");
        }
        return prefixOverride;
    }
}
