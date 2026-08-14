package com.playcity.notice.storage;

import org.bukkit.configuration.file.FileConfiguration;

import java.util.Locale;

public record MariaDbSettings(
        String host,
        int port,
        String database,
        String table,
        String settingsTable,
        String username,
        String password,
        boolean createDatabase,
        String sslMode,
        int connectTimeoutMs,
        int socketTimeoutMs,
        int maximumPoolSize
) implements DatabaseSettings {
    private static final int MAX_IDENTIFIER_LENGTH = 64;

    public MariaDbSettings {
        host = requireValidHost(host);
        if (port < 1 || port > 65_535) {
            throw new IllegalArgumentException("storage.mariadb.port 값은 1~65535 범위여야 합니다.");
        }
        database = requireValidIdentifier(database, "storage.mariadb.database");
        table = requireValidIdentifier(table, "storage.mariadb.table");
        settingsTable = requireValidIdentifier(settingsTable, "storage.mariadb.settings-table");
        if (table.equalsIgnoreCase(settingsTable)) {
            throw new IllegalArgumentException("메시지 테이블과 설정 테이블은 서로 다른 이름이어야 합니다.");
        }
        username = requireNonBlank(username, "storage.mariadb.username", 128);
        password = password == null ? "" : password;
        sslMode = normalizeSslMode(sslMode);
        if (connectTimeoutMs < 250 || connectTimeoutMs > 60_000) {
            throw new IllegalArgumentException("storage.mariadb.connect-timeout-ms 값은 250~60000 범위여야 합니다.");
        }
        if (socketTimeoutMs < 1_000 || socketTimeoutMs > 300_000) {
            throw new IllegalArgumentException("storage.mariadb.socket-timeout-ms 값은 1000~300000 범위여야 합니다.");
        }
        if (maximumPoolSize < 1 || maximumPoolSize > 10) {
            throw new IllegalArgumentException("storage.mariadb.maximum-pool-size 값은 1~10 범위여야 합니다.");
        }
    }

    public static MariaDbSettings fromConfig(FileConfiguration config) {
        return new MariaDbSettings(
                readString(config, "storage.mariadb.host", "localhost"),
                readInt(config, "storage.mariadb.port", 3306),
                readString(config, "storage.mariadb.database", "notice"),
                readString(config, "storage.mariadb.table", "notice_messages"),
                readString(config, "storage.mariadb.settings-table", "notice_settings"),
                readString(config, "storage.mariadb.username", "notice"),
                readString(config, "storage.mariadb.password", ""),
                readBoolean(config, "storage.mariadb.create-database", false),
                readString(config, "storage.mariadb.ssl-mode", "disable"),
                readInt(config, "storage.mariadb.connect-timeout-ms", 5_000),
                readInt(config, "storage.mariadb.socket-timeout-ms", 10_000),
                readInt(config, "storage.mariadb.maximum-pool-size", 4)
        );
    }

    @Override
    public StorageMethod method() {
        return StorageMethod.MARIADB;
    }

    @Override
    public String toString() {
        return "MariaDbSettings[host=" + host
                + ", port=" + port
                + ", database=" + database
                + ", table=" + table
                + ", settingsTable=" + settingsTable
                + ", username=" + username
                + ", password=<redacted>"
                + ", createDatabase=" + createDatabase
                + ", sslMode=" + sslMode
                + ", connectTimeoutMs=" + connectTimeoutMs
                + ", socketTimeoutMs=" + socketTimeoutMs
                + ", maximumPoolSize=" + maximumPoolSize
                + ']';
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

    private static int readInt(FileConfiguration config, String path, int fallback) {
        if (!config.contains(path)) {
            return fallback;
        }
        if (!config.isInt(path)) {
            throw new IllegalArgumentException(path + " 값은 정수여야 합니다.");
        }
        return config.getInt(path);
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

    private static String requireValidHost(String raw) {
        String value = requireNonBlank(raw, "storage.mariadb.host", 255);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            boolean valid = Character.isLetterOrDigit(c)
                    || c == '.'
                    || c == '-'
                    || c == '_'
                    || c == ':'
                    || c == '['
                    || c == ']';
            if (!valid) {
                throw new IllegalArgumentException("storage.mariadb.host 값에 허용되지 않는 문자가 있습니다.");
            }
        }
        if (value.indexOf(':') >= 0 && !(value.startsWith("[") && value.endsWith("]"))) {
            throw new IllegalArgumentException("IPv6 주소는 대괄호로 감싸야 합니다.");
        }
        return value;
    }

    private static String requireValidIdentifier(String raw, String path) {
        String value = requireNonBlank(raw, path, MAX_IDENTIFIER_LENGTH);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            boolean valid = ('a' <= c && c <= 'z')
                    || ('A' <= c && c <= 'Z')
                    || ('0' <= c && c <= '9')
                    || c == '_';
            if (!valid) {
                throw new IllegalArgumentException(path + " 값에는 영문자, 숫자, 밑줄만 사용할 수 있습니다.");
            }
        }
        return value;
    }

    private static String requireNonBlank(String raw, String path, int maximumLength) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException(path + " 값은 비어 있을 수 없습니다.");
        }
        String value = raw.trim();
        if (value.length() > maximumLength) {
            throw new IllegalArgumentException(path + " 값은 " + maximumLength + "자를 초과할 수 없습니다.");
        }
        return value;
    }

    private static String normalizeSslMode(String raw) {
        String value = raw == null ? "disable" : raw.trim().toLowerCase(Locale.ROOT);
        return switch (value) {
            case "disable", "trust", "verify-ca", "verify-full" -> value;
            default -> throw new IllegalArgumentException(
                    "storage.mariadb.ssl-mode 값은 disable, trust, verify-ca, verify-full 중 하나여야 합니다."
            );
        };
    }
}
