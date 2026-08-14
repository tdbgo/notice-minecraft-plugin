package com.playcity.notice;

import org.bukkit.ChatColor;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class NoticeText {
    private static final Pattern COMPACT_HEX_COLOR = Pattern.compile("(?i)&#([0-9a-f]{6})");

    private NoticeText() {
    }

    static String render(String prefix, String message) {
        String combined = NoticeFormatter.combine(prefix, message);
        Matcher matcher = COMPACT_HEX_COLOR.matcher(combined);
        StringBuffer expanded = new StringBuffer(combined.length() + 16);
        while (matcher.find()) {
            String hex = matcher.group(1);
            StringBuilder replacement = new StringBuilder("&x");
            for (int index = 0; index < hex.length(); index++) {
                replacement.append('&').append(hex.charAt(index));
            }
            matcher.appendReplacement(expanded, Matcher.quoteReplacement(replacement.toString()));
        }
        matcher.appendTail(expanded);
        return ChatColor.translateAlternateColorCodes('&', expanded.toString());
    }
}
