package com.playcity.notice.storage;

import com.playcity.notice.NoticeEntry;
import com.playcity.notice.NoticeSettings;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfEnvironmentVariable(named = "NOTICE_TEST_POSTGRES_HOST", matches = ".+")
class PostgresMessageStoreIntegrationTest {
    private static final NoticeSettings DEFAULTS = new NoticeSettings("[Notice]", 30, false, false, 10);

    private PostgresSettings settings;
    private PostgresMessageStore store;

    @BeforeEach
    void setUp() throws Exception {
        String host = System.getenv("NOTICE_TEST_POSTGRES_HOST");
        int port = Integer.parseInt(System.getenv().getOrDefault("NOTICE_TEST_POSTGRES_PORT", "5432"));
        String database = System.getenv().getOrDefault("NOTICE_TEST_POSTGRES_DATABASE", "notice_test");
        String schema = System.getenv().getOrDefault("NOTICE_TEST_POSTGRES_SCHEMA", "notice_test");
        String username = System.getenv().getOrDefault("NOTICE_TEST_POSTGRES_USERNAME", "notice");
        String password = System.getenv().getOrDefault("NOTICE_TEST_POSTGRES_PASSWORD", "notice-test");
        settings = new PostgresSettings(
                host, port, database, schema, "notice_messages_test", "notice_settings_test",
                username, password, "disable", 5_000, 10_000, 2
        );
        store = new PostgresMessageStore(Logger.getLogger("PostgresIntegrationTest"), settings);
        store.initialize();
        store.ensureSettingsRowExists(DEFAULTS);
        store.updateSettings(DEFAULTS);
        store.clearMessages();
    }

    @AfterEach
    void tearDown() throws Exception {
        if (store != null) {
            try {
                if (store.isReady()) {
                    store.updateSettings(DEFAULTS);
                    store.clearMessages();
                }
            } finally {
                store.close();
            }
        }
    }

    @Test
    void persistsMessagesSettingsMigrationAndRecoveryPaths() throws Exception {
        List<NoticeEntry> messages = store.addMessage("first", null);
        assertEquals(1, messages.size());

        messages = store.addMessage("second", "[Custom]");
        assertEquals("[Custom]", messages.get(1).prefixOverride());
        assertEquals("updated", store.setMessage(1, "updated").get(0).message());
        assertNull(store.setMessagePrefix(2, null).get(1).prefixOverride());

        List<NoticeEntry> beforeInvalidReplace = store.loadState(DEFAULTS).messages();
        assertThrows(IllegalArgumentException.class, () -> store.migrateMessages(List.of(""), true));
        assertEquals(beforeInvalidReplace, store.loadState(DEFAULTS).messages());

        DatabaseStore.MigrationResult migration = store.migrateMessages(
                List.of("replacement one", "replacement two"),
                true
        );
        assertEquals(2, migration.migratedCount());
        assertEquals(List.of("replacement one", "replacement two"),
                migration.messages().stream().map(NoticeEntry::message).toList());

        DatabaseStore.RemovalResult removal = store.removeMessage(1);
        assertEquals("replacement one", removal.removedMessage());

        NoticeSettings updated = new NoticeSettings("[Updated]", 45, true, true, 5);
        store.updateSettings(updated);
        assertEquals(updated, store.loadState(DEFAULTS).settings());

        updateRawInterval(0);
        SQLException invalidSettings = assertThrows(SQLException.class, () -> store.loadState(DEFAULTS));
        assertTrue(invalidSettings.getMessage().contains("id=1"));
        store.updateSettings(DEFAULTS);
        assertEquals(DEFAULTS, store.loadState(DEFAULTS).settings());
    }

    @Test
    void rejectsInvalidMessageRowWithoutChangingValidRows() throws Exception {
        List<NoticeEntry> before = store.addMessage("valid", null);
        int invalidId = insertRawMessage("   ");

        SQLException failure = assertThrows(SQLException.class, () -> store.loadState(DEFAULTS));
        assertTrue(failure.getMessage().contains("id=" + invalidId));

        deleteMessageById(invalidId);
        assertEquals(before, store.loadState(DEFAULTS).messages());
    }

    private int insertRawMessage(String message) throws Exception {
        String sql = "INSERT INTO " + messageTableSql()
                + " (message, prefix_override) VALUES (?, NULL) RETURNING id";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, message);
            try (ResultSet resultSet = statement.executeQuery()) {
                assertTrue(resultSet.next());
                return resultSet.getInt(1);
            }
        }
    }

    private void deleteMessageById(int id) throws Exception {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM " + messageTableSql() + " WHERE id = ?"
             )) {
            statement.setInt(1, id);
            assertEquals(1, statement.executeUpdate());
        }
    }

    private void updateRawInterval(int intervalSeconds) throws Exception {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE " + settingsTableSql() + " SET interval_seconds = ? WHERE id = 1"
             )) {
            statement.setInt(1, intervalSeconds);
            assertEquals(1, statement.executeUpdate());
        }
    }

    private Connection openConnection() throws SQLException {
        String url = "jdbc:postgresql://" + settings.host() + ":" + settings.port() + "/" + settings.database()
                + "?sslmode=" + settings.sslMode();
        return DriverManager.getConnection(url, settings.username(), settings.password());
    }

    private String messageTableSql() {
        return qualifiedName(settings.schema(), settings.table());
    }

    private String settingsTableSql() {
        return qualifiedName(settings.schema(), settings.settingsTable());
    }

    private static String qualifiedName(String schema, String table) {
        return "\"" + schema + "\".\"" + table + "\"";
    }
}
