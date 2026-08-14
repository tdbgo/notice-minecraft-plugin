package com.playcity.notice.storage;

import com.playcity.notice.NoticeConfiguration;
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
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfEnvironmentVariable(named = "NOTICE_TEST_MARIADB_HOST", matches = ".+")
class MariaDbMessageStoreIntegrationTest {
    private static final NoticeSettings DEFAULTS = new NoticeSettings("[Notice]", 30, false, false, 10);

    private MariaDbSettings settings;
    private MariaDbMessageStore store;

    @BeforeEach
    void setUp() throws Exception {
        String host = System.getenv("NOTICE_TEST_MARIADB_HOST");
        int port = Integer.parseInt(System.getenv().getOrDefault("NOTICE_TEST_MARIADB_PORT", "3306"));
        String username = System.getenv().getOrDefault("NOTICE_TEST_MARIADB_USERNAME", "notice");
        String password = System.getenv().getOrDefault("NOTICE_TEST_MARIADB_PASSWORD", "notice-test");
        settings = new MariaDbSettings(
                host,
                port,
                "notice_test",
                "notice_messages_test",
                "notice_settings_test",
                username,
                password,
                false,
                "disable",
                5_000,
                10_000,
                2
        );
        store = new MariaDbMessageStore(Logger.getLogger("NoticeIntegrationTest"), settings);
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
    void persistsMessagesSettingsAndAtomicReplacement() throws Exception {
        List<NoticeEntry> messages = store.addMessage("first", null);
        assertEquals(1, messages.size());

        messages = store.addMessage("second", "[Custom]");
        assertEquals(2, messages.size());
        assertEquals("[Custom]", messages.get(1).prefixOverride());

        messages = store.setMessage(1, "updated");
        assertEquals("updated", messages.get(0).message());

        messages = store.setMessagePrefix(2, null);
        assertNull(messages.get(1).prefixOverride());

        List<NoticeEntry> beforeInvalidReplace = store.loadState(DEFAULTS).messages();
        assertThrows(
                IllegalArgumentException.class,
                () -> store.migrateMessages(List.of(""), true)
        );
        assertEquals(beforeInvalidReplace, store.loadState(DEFAULTS).messages());

        MariaDbMessageStore.MigrationResult migration = store.migrateMessages(
                List.of("replacement one", "replacement two"),
                true
        );
        assertEquals(2, migration.migratedCount());
        assertEquals(List.of("replacement one", "replacement two"),
                migration.messages().stream().map(NoticeEntry::message).toList());

        assertThrows(IllegalArgumentException.class, () -> store.setMessage(99, "missing"));
        assertEquals(migration.messages(), store.loadState(DEFAULTS).messages());

        MariaDbMessageStore.RemovalResult removal = store.removeMessage(1);
        assertEquals("replacement one", removal.removedMessage());
        assertEquals(1, removal.messages().size());

        NoticeSettings updatedSettings = new NoticeSettings("[Updated]", 45, true, true, 5);
        store.updateSettings(updatedSettings);
        MariaDbMessageStore.StoredNoticeState state = store.loadState(DEFAULTS);
        assertEquals(updatedSettings, state.settings());
        assertEquals("replacement two", state.messages().get(0).message());
    }

    @Test
    void rejectsOversizedMigrationWithoutChangingStoredMessages() throws Exception {
        List<NoticeEntry> before = store.addMessage("existing", null);
        List<String> oversized = Collections.nCopies(NoticeConfiguration.MAX_MESSAGES + 1, "message");

        assertThrows(IllegalArgumentException.class, () -> store.migrateMessages(oversized, true));
        assertEquals(before, store.loadState(DEFAULTS).messages());
    }

    @Test
    void rejectsInvalidMessageRowAndRecoversWithoutChangingValidRows() throws Exception {
        List<NoticeEntry> before = store.addMessage("valid", null);
        int invalidId = insertRawMessage("   ");

        SQLException failure = assertThrows(SQLException.class, () -> store.loadState(DEFAULTS));
        assertTrue(failure.getMessage().contains("id=" + invalidId));

        deleteMessageById(invalidId);
        assertEquals(before, store.loadState(DEFAULTS).messages());
    }

    @Test
    void rejectsInvalidSettingsRowAndRecoversWithLastValidMessages() throws Exception {
        List<NoticeEntry> before = store.addMessage("valid", null);
        updateRawInterval(0);

        SQLException failure = assertThrows(SQLException.class, () -> store.loadState(DEFAULTS));
        assertTrue(failure.getMessage().contains("id=1"));

        store.updateSettings(DEFAULTS);
        MariaDbMessageStore.StoredNoticeState recovered = store.loadState(DEFAULTS);
        assertEquals(DEFAULTS, recovered.settings());
        assertEquals(before, recovered.messages());
    }

    @Test
    void rejectsMoreThanTenThousandRowsWithoutDeletingStoredData() throws Exception {
        store.addMessage("existing", null);
        insertRawMessages(NoticeConfiguration.MAX_MESSAGES);

        SQLException failure = assertThrows(SQLException.class, () -> store.loadState(DEFAULTS));
        assertTrue(failure.getMessage().contains(Integer.toString(NoticeConfiguration.MAX_MESSAGES)));
        assertEquals(NoticeConfiguration.MAX_MESSAGES + 1, countMessages());
    }

    private int insertRawMessage(String message) throws Exception {
        String sql = "INSERT INTO " + messageTableSql() + " (message, prefix_override) VALUES (?, NULL)";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, message);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                assertTrue(keys.next());
                return keys.getInt(1);
            }
        }
    }

    private void insertRawMessages(int count) throws Exception {
        String sql = "INSERT INTO " + messageTableSql() + " (message, prefix_override) VALUES (?, NULL)";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            connection.setAutoCommit(false);
            try {
                for (int i = 0; i < count; i++) {
                    statement.setString(1, "bulk-" + i);
                    statement.addBatch();
                }
                statement.executeBatch();
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    private void deleteMessageById(int id) throws Exception {
        String sql = "DELETE FROM " + messageTableSql() + " WHERE id = ?";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            assertEquals(1, statement.executeUpdate());
        }
    }

    private void updateRawInterval(int intervalSeconds) throws Exception {
        String sql = "UPDATE " + settingsTableSql() + " SET interval_seconds = ? WHERE id = 1";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, intervalSeconds);
            assertEquals(1, statement.executeUpdate());
        }
    }

    private int countMessages() throws Exception {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM " + messageTableSql());
             ResultSet resultSet = statement.executeQuery()) {
            assertTrue(resultSet.next());
            return resultSet.getInt(1);
        }
    }

    private Connection openConnection() throws SQLException {
        String url = "jdbc:mariadb://" + settings.host() + ":" + settings.port() + "/" + settings.database()
                + "?connectTimeout=" + settings.connectTimeoutMs()
                + "&socketTimeout=" + settings.socketTimeoutMs()
                + "&sslMode=" + settings.sslMode()
                + "&allowLocalInfile=false";
        return DriverManager.getConnection(url, settings.username(), settings.password());
    }

    private String messageTableSql() {
        return qualifiedName(settings.database(), settings.table());
    }

    private String settingsTableSql() {
        return qualifiedName(settings.database(), settings.settingsTable());
    }

    private static String qualifiedName(String database, String table) {
        return "`" + database + "`.`" + table + "`";
    }
}
