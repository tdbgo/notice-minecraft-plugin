package com.playcity.notice.storage;

import java.util.Locale;

public enum StorageMethod {
    YAML("yaml", "YAML"),
    MARIADB("mariadb", "MariaDB"),
    POSTGRESQL("postgresql", "PostgreSQL");

    private final String id;
    private final String displayName;

    StorageMethod(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public boolean isDatabase() {
        return this != YAML;
    }

    public static StorageMethod parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return YAML;
        }
        String v = raw.trim().toLowerCase(Locale.ROOT);
        return switch (v) {
            case "yaml", "yml", "config" -> YAML;
            case "mariadb", "mysql" -> MARIADB;
            case "postgresql", "postgres", "pgsql", "pg", "pgdb" -> POSTGRESQL;
            default -> throw new IllegalArgumentException("지원하지 않는 storage.method 값입니다: " + raw);
        };
    }
}
