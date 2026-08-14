package com.playcity.notice;

import com.playcity.notice.storage.StorageMethod;
import org.bukkit.configuration.file.FileConfiguration;

public record NoticeSettings(
        String prefix,
        int intervalSeconds,
        boolean shuffle,
        boolean consoleOutput,
        int syncIntervalMinutes
) {
    public static final int MAX_INTERVAL_SECONDS = 86_400;
    public static final int MAX_SYNC_INTERVAL_MINUTES = 10_080;

    public NoticeSettings {
        prefix = prefix == null ? "" : prefix;
        if (prefix.length() > NoticeEntry.MAX_PREFIX_LENGTH) {
            throw new IllegalArgumentException("prefix는 " + NoticeEntry.MAX_PREFIX_LENGTH + "자를 초과할 수 없습니다.");
        }
        if (intervalSeconds < 1 || intervalSeconds > MAX_INTERVAL_SECONDS) {
            throw new IllegalArgumentException("interval은 1~" + MAX_INTERVAL_SECONDS + "초여야 합니다.");
        }
        if (syncIntervalMinutes < 0 || syncIntervalMinutes > MAX_SYNC_INTERVAL_MINUTES) {
            throw new IllegalArgumentException("sync-interval-minutes는 0~" + MAX_SYNC_INTERVAL_MINUTES + "분이어야 합니다.");
        }
    }

    public static NoticeSettings fromConfig(FileConfiguration config, StorageMethod storageMethod) {
        String prefix = readString(config, "prefix", "");
        int intervalSeconds = readInt(config, "interval", 30, 1, MAX_INTERVAL_SECONDS);
        boolean shuffle = readBoolean(config, "shuffle", false);
        boolean consoleOutput = readBoolean(config, "console", false);
        String syncPath = storageMethod == StorageMethod.POSTGRESQL
                ? "storage.postgresql.sync-interval-minutes"
                : "storage.mariadb.sync-interval-minutes";
        int syncMinutes = readInt(
                config,
                syncPath,
                10,
                0,
                MAX_SYNC_INTERVAL_MINUTES
        );
        return new NoticeSettings(prefix, intervalSeconds, shuffle, consoleOutput, syncMinutes);
    }

    private static String readString(FileConfiguration config, String path, String fallback) {
        if (!config.contains(path)) {
            return fallback;
        }
        if (!config.isString(path)) {
            throw new IllegalArgumentException(path + " 값은 문자열이어야 합니다.");
        }
        return config.getString(path, fallback);
    }

    private static int readInt(FileConfiguration config, String path, int fallback, int minimum, int maximum) {
        if (!config.contains(path)) {
            return fallback;
        }
        if (!config.isInt(path)) {
            throw new IllegalArgumentException(path + " 값은 정수여야 합니다.");
        }
        int value = config.getInt(path);
        if (value < minimum || value > maximum) {
            throw new IllegalArgumentException(path + " 값은 " + minimum + "~" + maximum + " 범위여야 합니다.");
        }
        return value;
    }

    private static boolean readBoolean(FileConfiguration config, String path, boolean fallback) {
        if (!config.contains(path)) {
            return fallback;
        }
        if (!config.isBoolean(path)) {
            throw new IllegalArgumentException(path + " 값은 true 또는 false여야 합니다.");
        }
        return config.getBoolean(path);
    }
}
