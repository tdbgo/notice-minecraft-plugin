package com.playcity.notice;

import com.playcity.notice.storage.MariaDbSettings;
import com.playcity.notice.storage.DatabaseSettings;
import com.playcity.notice.storage.PostgresSettings;
import com.playcity.notice.storage.StorageMethod;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.List;

public record NoticeConfiguration(
        boolean enabled,
        NoticeLanguage language,
        StorageMethod storageMethod,
        NoticeSettings settings,
        List<NoticeEntry> yamlMessages,
        MariaDbSettings mariaDbSettings,
        PostgresSettings postgresSettings
) {
    public static final int MAX_MESSAGES = 10_000;

    public NoticeConfiguration {
        if (yamlMessages.size() > MAX_MESSAGES) {
            throw new IllegalArgumentException("messages는 " + MAX_MESSAGES + "개를 초과할 수 없습니다.");
        }
        yamlMessages = List.copyOf(yamlMessages);
        if (storageMethod == StorageMethod.MARIADB && mariaDbSettings == null) {
            throw new IllegalArgumentException("MariaDB 설정이 없습니다.");
        }
        if (storageMethod == StorageMethod.POSTGRESQL && postgresSettings == null) {
            throw new IllegalArgumentException("PostgreSQL 설정이 없습니다.");
        }
    }

    public static NoticeConfiguration fromConfig(FileConfiguration config) {
        boolean enabled = readBoolean(config, "enabled", true);
        NoticeLanguage language = NoticeLanguage.parse(readString(config, "language", "ko"));
        StorageMethod storageMethod = StorageMethod.parse(readString(config, "storage.method", "yaml"));
        NoticeSettings settings = NoticeSettings.fromConfig(config, storageMethod);
        List<NoticeEntry> messages = readMessages(config);
        MariaDbSettings mariaDbSettings = storageMethod == StorageMethod.MARIADB
                ? MariaDbSettings.fromConfig(config)
                : null;
        PostgresSettings postgresSettings = storageMethod == StorageMethod.POSTGRESQL
                ? PostgresSettings.fromConfig(config)
                : null;
        return new NoticeConfiguration(
                enabled,
                language,
                storageMethod,
                settings,
                messages,
                mariaDbSettings,
                postgresSettings
        );
    }

    public DatabaseSettings databaseSettings() {
        return switch (storageMethod) {
            case YAML -> null;
            case MARIADB -> mariaDbSettings;
            case POSTGRESQL -> postgresSettings;
        };
    }

    private static List<NoticeEntry> readMessages(FileConfiguration config) {
        if (!config.contains("messages")) {
            return List.of();
        }
        if (!config.isList("messages")) {
            throw new IllegalArgumentException("messages 값은 문자열 목록이어야 합니다.");
        }
        List<?> configured = config.getList("messages", List.of());
        if (configured.size() > MAX_MESSAGES) {
            throw new IllegalArgumentException("messages는 " + MAX_MESSAGES + "개를 초과할 수 없습니다.");
        }
        List<NoticeEntry> messages = new ArrayList<>(configured.size());
        for (int i = 0; i < configured.size(); i++) {
            Object value = configured.get(i);
            if (!(value instanceof String message)) {
                throw new IllegalArgumentException("messages[" + i + "] 값은 문자열이어야 합니다.");
            }
            messages.add(new NoticeEntry(message, null));
        }
        return messages;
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
