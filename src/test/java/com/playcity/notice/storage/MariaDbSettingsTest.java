package com.playcity.notice.storage;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MariaDbSettingsTest {
    @Test
    void normalizesSafeValues() {
        MariaDbSettings settings = settings(" localhost ", 3306, "verify-full", 4);

        assertEquals("localhost", settings.host());
        assertEquals("verify-full", settings.sslMode());
        assertEquals(4, settings.maximumPoolSize());
    }

    @Test
    void rejectsJdbcUrlInjectionAndInvalidIdentifiers() {
        assertThrows(
                IllegalArgumentException.class,
                () -> settings("localhost?sslMode=disable", 3306, "verify-full", 4)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new MariaDbSettings(
                        "localhost",
                        3306,
                        "notice-prod",
                        "messages",
                        "settings",
                        "notice",
                        "",
                        false,
                        "disable",
                        5_000,
                        10_000,
                        4
                )
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new MariaDbSettings(
                        "localhost",
                        3306,
                        "notice",
                        "same_table",
                        "same_table",
                        "notice",
                        "",
                        false,
                        "disable",
                        5_000,
                        10_000,
                        4
                )
        );
    }

    @Test
    void rejectsInvalidPortsSslModesAndPoolSizes() {
        assertThrows(IllegalArgumentException.class, () -> settings("localhost", 0, "disable", 4));
        assertThrows(IllegalArgumentException.class, () -> settings("localhost", 3306, "required", 4));
        assertThrows(IllegalArgumentException.class, () -> settings("localhost", 3306, "disable", 0));
    }

    private static MariaDbSettings settings(String host, int port, String sslMode, int poolSize) {
        return new MariaDbSettings(
                host,
                port,
                "notice",
                "notice_messages",
                "notice_settings",
                "notice",
                "",
                false,
                sslMode,
                5_000,
                10_000,
                poolSize
        );
    }
}
