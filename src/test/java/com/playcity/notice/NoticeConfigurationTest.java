package com.playcity.notice;

import com.playcity.notice.storage.StorageMethod;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NoticeConfigurationTest {
    @Test
    void bundledDefaultConfigurationIsValid() throws Exception {
        YamlConfiguration yaml = new YamlConfiguration();
        try (InputStream stream = getClass().getResourceAsStream("/config.yml")) {
            assertNotNull(stream);
            yaml.load(new InputStreamReader(stream, StandardCharsets.UTF_8));
        }

        NoticeConfiguration configuration = NoticeConfiguration.fromConfig(yaml);
        assertEquals(StorageMethod.YAML, configuration.storageMethod());
        assertEquals(NoticeLanguage.KOREAN, configuration.language());
        assertEquals(2, configuration.yamlMessages().size());
    }

    @Test
    void appliesSafeDefaults() {
        NoticeConfiguration configuration = NoticeConfiguration.fromConfig(new YamlConfiguration());

        assertTrue(configuration.enabled());
        assertEquals(NoticeLanguage.KOREAN, configuration.language());
        assertEquals(StorageMethod.YAML, configuration.storageMethod());
        assertEquals(30, configuration.settings().intervalSeconds());
        assertEquals(List.of(), configuration.yamlMessages());
    }

    @Test
    void parsesYamlMessagesAndFlags() {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("enabled", false);
        yaml.set("language", "en");
        yaml.set("shuffle", true);
        yaml.set("console", true);
        yaml.set("messages", List.of("one", "two"));

        NoticeConfiguration configuration = NoticeConfiguration.fromConfig(yaml);

        assertFalse(configuration.enabled());
        assertEquals(NoticeLanguage.ENGLISH, configuration.language());
        assertTrue(configuration.settings().shuffle());
        assertTrue(configuration.settings().consoleOutput());
        assertEquals(2, configuration.yamlMessages().size());
    }

    @Test
    void rejectsUnknownStorageAndInvalidMessageTypes() {
        YamlConfiguration unknownStorage = new YamlConfiguration();
        unknownStorage.set("storage.method", "redis");
        assertThrows(IllegalArgumentException.class, () -> NoticeConfiguration.fromConfig(unknownStorage));

        YamlConfiguration invalidMessages = new YamlConfiguration();
        invalidMessages.set("messages", List.of("valid", 42));
        assertThrows(IllegalArgumentException.class, () -> NoticeConfiguration.fromConfig(invalidMessages));

        YamlConfiguration invalidLanguage = new YamlConfiguration();
        invalidLanguage.set("language", "de");
        assertThrows(IllegalArgumentException.class, () -> NoticeConfiguration.fromConfig(invalidLanguage));
    }

    @Test
    void createsValidatedMariaDbSettings() {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("storage.method", "mariadb");

        NoticeConfiguration configuration = NoticeConfiguration.fromConfig(yaml);

        assertEquals(StorageMethod.MARIADB, configuration.storageMethod());
        assertNotNull(configuration.mariaDbSettings());
        assertEquals("notice", configuration.mariaDbSettings().username());
        assertFalse(configuration.mariaDbSettings().createDatabase());
    }

    @Test
    void createsValidatedPostgresSettingsAndUsesItsSyncInterval() {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("storage.method", "postgresql");
        yaml.set("storage.postgresql.sync-interval-minutes", 17);

        NoticeConfiguration configuration = NoticeConfiguration.fromConfig(yaml);

        assertEquals(StorageMethod.POSTGRESQL, configuration.storageMethod());
        assertNotNull(configuration.postgresSettings());
        assertEquals("notice", configuration.postgresSettings().username());
        assertEquals("public", configuration.postgresSettings().schema());
        assertEquals(17, configuration.settings().syncIntervalMinutes());
        assertEquals(configuration.postgresSettings(), configuration.databaseSettings());
    }

    @Test
    void rejectsTooManyMessagesAtTheDomainBoundary() {
        List<NoticeEntry> messages = Collections.nCopies(
                NoticeConfiguration.MAX_MESSAGES + 1,
                new NoticeEntry("message", null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new NoticeConfiguration(
                        true,
                        NoticeLanguage.KOREAN,
                        StorageMethod.YAML,
                        new NoticeSettings("", 30, false, false, 10),
                        messages,
                        null,
                        null
                )
        );
    }
}
