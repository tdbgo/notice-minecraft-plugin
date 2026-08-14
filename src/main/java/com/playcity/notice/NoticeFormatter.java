package com.playcity.notice;

final class NoticeFormatter {
    private NoticeFormatter() {
    }

    static String combine(String prefixRaw, String messageRaw) {
        String prefix = prefixRaw == null ? "" : prefixRaw;
        String message = messageRaw == null ? "" : messageRaw;
        if (prefix.isEmpty()) {
            return message;
        }
        return prefixEndsWithWhitespaceAfterStrippingCodes(prefix)
                ? prefix + message
                : prefix + " " + message;
    }

    private static boolean prefixEndsWithWhitespaceAfterStrippingCodes(String prefixRaw) {
        int end = prefixRaw.length();
        while (end > 0) {
            int stripped = stripTrailingLegacyCode(prefixRaw, end);
            if (stripped == end) {
                break;
            }
            end = stripped;
        }
        return end > 0 && Character.isWhitespace(prefixRaw.charAt(end - 1));
    }

    private static int stripTrailingLegacyCode(String input, int endExclusive) {
        if (endExclusive >= 14) {
            char marker = input.charAt(endExclusive - 14);
            char x = input.charAt(endExclusive - 13);
            if ((marker == '&' || marker == '§') && (x == 'x' || x == 'X')) {
                boolean valid = true;
                for (int i = 0; i < 6; i++) {
                    int index = endExclusive - 12 + (i * 2);
                    char separator = input.charAt(index);
                    char hex = input.charAt(index + 1);
                    if (!((separator == '&' || separator == '§') && isHexChar(hex))) {
                        valid = false;
                        break;
                    }
                }
                if (valid) {
                    return endExclusive - 14;
                }
            }
        }

        if (endExclusive >= 8) {
            char marker = input.charAt(endExclusive - 8);
            char hash = input.charAt(endExclusive - 7);
            if ((marker == '&' || marker == '§')
                    && hash == '#'
                    && isHexSequence(input, endExclusive - 6, endExclusive)) {
                return endExclusive - 8;
            }
        }

        if (endExclusive >= 2) {
            char marker = input.charAt(endExclusive - 2);
            char code = input.charAt(endExclusive - 1);
            if ((marker == '&' || marker == '§') && isLegacyCodeChar(code)) {
                return endExclusive - 2;
            }
        }

        return endExclusive;
    }

    private static boolean isLegacyCodeChar(char value) {
        if ('0' <= value && value <= '9') {
            return true;
        }
        char lower = Character.toLowerCase(value);
        return ('a' <= lower && lower <= 'f')
                || ('k' <= lower && lower <= 'o')
                || lower == 'r';
    }

    private static boolean isHexSequence(String input, int startInclusive, int endExclusive) {
        for (int i = startInclusive; i < endExclusive; i++) {
            if (!isHexChar(input.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static boolean isHexChar(char value) {
        if ('0' <= value && value <= '9') {
            return true;
        }
        char lower = Character.toLowerCase(value);
        return 'a' <= lower && lower <= 'f';
    }
}
