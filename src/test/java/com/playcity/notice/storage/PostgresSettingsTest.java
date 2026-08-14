package com.playcity.notice.storage;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PostgresSettingsTest {
    @Test
    void normalizesSafeValuesAndRedactsPassword() {
        PostgresSettings settings = settings(" localhost ", 5432, "verify-full", 4);

        assertEquals("localhost", settings.host());
        assertEquals("verify-full", settings.sslMode());
        assertEquals(StorageMethod.POSTGRESQL, settings.method());
        assertFalse(settings.toString().contains("secret"));
    }

    @Test
    void rejectsJdbcUrlInjectionAndInvalidIdentifiers() {
        assertThrows(
                IllegalArgumentException.class,
                () -> settings("localhost?sslmode=disable", 5432, "prefer", 4)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new PostgresSettings(
                        "localhost", 5432, "notice", "invalid-schema", "messages", "settings",
                        "notice", "", "prefer", 5_000, 10_000, 4
                )
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new PostgresSettings(
                        "localhost", 5432, "notice", "public", "same_table", "same_table",
                        "notice", "", "prefer", 5_000, 10_000, 4
                )
        );
    }

    @Test
    void rejectsInvalidPortsSslModesAndPoolSizes() {
        assertThrows(IllegalArgumentException.class, () -> settings("localhost", 0, "prefer", 4));
        assertThrows(IllegalArgumentException.class, () -> settings("localhost", 5432, "trust", 4));
        assertThrows(IllegalArgumentException.class, () -> settings("localhost", 5432, "prefer", 0));
    }

    private static PostgresSettings settings(String host, int port, String sslMode, int poolSize) {
        return new PostgresSettings(
                host,
                port,
                "notice",
                "public",
                "notice_messages",
                "notice_settings",
                "notice",
                "secret",
                sslMode,
                5_000,
                10_000,
                poolSize
        );
    }
}
