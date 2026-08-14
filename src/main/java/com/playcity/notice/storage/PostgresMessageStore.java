package com.playcity.notice.storage;

import com.playcity.notice.NoticeConfiguration;
import com.playcity.notice.NoticeEntry;
import com.playcity.notice.NoticeSettings;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class PostgresMessageStore implements DatabaseStore {
    private static final int QUERY_TIMEOUT_SECONDS = 10;

    private final Logger logger;
    private final PostgresSettings settings;
    private final String messageTableSql;
    private final String settingsTableSql;

    private volatile HikariDataSource dataSource;

    public PostgresMessageStore(Logger logger, PostgresSettings settings) {
        this.logger = Objects.requireNonNull(logger, "logger");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messageTableSql = qualifiedName(settings.schema(), settings.table());
        this.settingsTableSql = qualifiedName(settings.schema(), settings.settingsTable());
    }

    public PostgresSettings settings() {
        return settings;
    }

    @Override
    public boolean isReady() {
        HikariDataSource current = dataSource;
        return current != null && !current.isClosed();
    }

    @Override
    public void initialize() throws SQLException {
        close();
        loadDriver();

        HikariConfig hikari = new HikariConfig();
        hikari.setPoolName("Notice-PostgreSQL");
        hikari.setDriverClassName("org.postgresql.Driver");
        hikari.setJdbcUrl(jdbcUrl());
        hikari.setUsername(settings.username());
        hikari.setPassword(settings.password());
        hikari.setMaximumPoolSize(settings.maximumPoolSize());
        hikari.setMinimumIdle(1);
        hikari.setConnectionTimeout(settings.connectTimeoutMs());
        hikari.setValidationTimeout(Math.max(250L, Math.min(3_000L, settings.connectTimeoutMs())));
        hikari.setInitializationFailTimeout(settings.connectTimeoutMs());
        hikari.setKeepaliveTime(120_000L);
        hikari.setMaxLifetime(1_800_000L);
        hikari.setLeakDetectionThreshold(0L);

        HikariDataSource candidate = new HikariDataSource(hikari);
        dataSource = candidate;
        try {
            ensureSchema();
            ensureMessageTableSchema();
            ensureSettingsTableSchema();
        } catch (SQLException | RuntimeException exception) {
            dataSource = null;
            candidate.close();
            throw exception;
        }
    }

    @Override
    public void ensureSettingsRowExists(NoticeSettings defaults) throws SQLException {
        Objects.requireNonNull(defaults, "defaults");
        String sql = "INSERT INTO " + settingsTableSql
                + " (id, prefix, interval_seconds, shuffle, console, sync_interval_minutes)"
                + " VALUES (1, ?, ?, ?, ?, ?) ON CONFLICT (id) DO NOTHING";
        try (Connection connection = requireDataSource().getConnection();
             PreparedStatement statement = prepare(connection, sql)) {
            bindSettings(statement, defaults);
            statement.executeUpdate();
        }
    }

    @Override
    public StoredNoticeState loadState(NoticeSettings defaults) throws SQLException {
        Objects.requireNonNull(defaults, "defaults");
        return inTransaction(true, connection -> new StoredNoticeState(
                loadSettings(connection, defaults),
                loadMessages(connection)
        ));
    }

    @Override
    public List<NoticeEntry> addMessage(String message, String prefixOverride) throws SQLException {
        NoticeEntry entry = new NoticeEntry(message, prefixOverride);
        return inTransaction(false, connection -> {
            String sql = "INSERT INTO " + messageTableSql + " (message, prefix_override) VALUES (?, ?)";
            try (PreparedStatement statement = prepare(connection, sql)) {
                statement.setString(1, entry.message());
                statement.setString(2, entry.prefixOverride());
                statement.executeUpdate();
            }
            return loadMessages(connection);
        });
    }

    @Override
    public List<NoticeEntry> setMessage(int index1Based, String message) throws SQLException {
        NoticeEntry.requireValidMessage(message);
        return inTransaction(false, connection -> {
            IndexedMessage target = findMessageByIndex(connection, index1Based);
            String sql = "UPDATE " + messageTableSql + " SET message = ? WHERE id = ?";
            try (PreparedStatement statement = prepare(connection, sql)) {
                statement.setString(1, message);
                statement.setInt(2, target.id());
                requireSingleRow(statement.executeUpdate());
            }
            return loadMessages(connection);
        });
    }

    @Override
    public List<NoticeEntry> setMessagePrefix(int index1Based, String prefixOverride) throws SQLException {
        String normalizedPrefix = NoticeEntry.normalizePrefixOverride(prefixOverride);
        return inTransaction(false, connection -> {
            IndexedMessage target = findMessageByIndex(connection, index1Based);
            String sql = "UPDATE " + messageTableSql + " SET prefix_override = ? WHERE id = ?";
            try (PreparedStatement statement = prepare(connection, sql)) {
                statement.setString(1, normalizedPrefix);
                statement.setInt(2, target.id());
                requireSingleRow(statement.executeUpdate());
            }
            return loadMessages(connection);
        });
    }

    @Override
    public RemovalResult removeMessage(int index1Based) throws SQLException {
        return inTransaction(false, connection -> {
            IndexedMessage target = findMessageByIndex(connection, index1Based);
            String sql = "DELETE FROM " + messageTableSql + " WHERE id = ?";
            try (PreparedStatement statement = prepare(connection, sql)) {
                statement.setInt(1, target.id());
                requireSingleRow(statement.executeUpdate());
            }
            return new RemovalResult(target.message(), loadMessages(connection));
        });
    }

    @Override
    public ClearResult clearMessages() throws SQLException {
        return inTransaction(false, connection -> {
            int removed;
            try (PreparedStatement statement = prepare(connection, "DELETE FROM " + messageTableSql)) {
                removed = statement.executeUpdate();
            }
            return new ClearResult(removed, List.of());
        });
    }

    @Override
    public MigrationResult migrateMessages(List<String> messages, boolean replace) throws SQLException {
        Objects.requireNonNull(messages, "messages");
        requireMessageCountWithinLimit(messages.size());
        List<String> validated = new ArrayList<>(messages.size());
        for (String message : messages) {
            validated.add(NoticeEntry.requireValidMessage(message));
        }
        return inTransaction(false, connection -> {
            if (replace) {
                try (PreparedStatement statement = prepare(connection, "DELETE FROM " + messageTableSql)) {
                    statement.executeUpdate();
                }
            }

            int inserted = 0;
            if (!validated.isEmpty()) {
                String sql = "INSERT INTO " + messageTableSql + " (message, prefix_override) VALUES (?, NULL)";
                try (PreparedStatement statement = prepare(connection, sql)) {
                    for (String message : validated) {
                        statement.setString(1, message);
                        statement.addBatch();
                        inserted++;
                    }
                    statement.executeBatch();
                }
            }
            return new MigrationResult(inserted, loadMessages(connection));
        });
    }

    @Override
    public void updateSettings(NoticeSettings updated) throws SQLException {
        Objects.requireNonNull(updated, "updated");
        String sql = "INSERT INTO " + settingsTableSql
                + " (id, prefix, interval_seconds, shuffle, console, sync_interval_minutes)"
                + " VALUES (1, ?, ?, ?, ?, ?)"
                + " ON CONFLICT (id) DO UPDATE SET prefix = EXCLUDED.prefix,"
                + " interval_seconds = EXCLUDED.interval_seconds, shuffle = EXCLUDED.shuffle,"
                + " console = EXCLUDED.console, sync_interval_minutes = EXCLUDED.sync_interval_minutes";
        try (Connection connection = requireDataSource().getConnection();
             PreparedStatement statement = prepare(connection, sql)) {
            bindSettings(statement, updated);
            statement.executeUpdate();
        }
    }

    @Override
    public void close() {
        HikariDataSource current = dataSource;
        dataSource = null;
        if (current == null) {
            return;
        }
        try {
            current.close();
        } catch (RuntimeException exception) {
            logger.log(Level.WARNING, "PostgreSQL 연결 풀을 닫는 중 오류가 발생했습니다.", exception);
        }
    }

    private List<NoticeEntry> loadMessages(Connection connection) throws SQLException {
        String sql = "SELECT id, message, prefix_override FROM " + messageTableSql
                + " ORDER BY id ASC LIMIT ?";
        try (PreparedStatement statement = prepare(connection, sql)) {
            statement.setInt(1, NoticeConfiguration.MAX_MESSAGES + 1);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<NoticeEntry> messages = new ArrayList<>();
                while (resultSet.next()) {
                    if (messages.size() == NoticeConfiguration.MAX_MESSAGES) {
                        throw new SQLException(
                                "PostgreSQL 공지는 " + NoticeConfiguration.MAX_MESSAGES + "개를 초과할 수 없습니다."
                        );
                    }
                    int id = resultSet.getInt(1);
                    try {
                        messages.add(new NoticeEntry(resultSet.getString(2), resultSet.getString(3)));
                    } catch (IllegalArgumentException | NullPointerException exception) {
                        throw new SQLException("PostgreSQL 공지 행이 올바르지 않습니다. id=" + id, exception);
                    }
                }
                return messages;
            }
        }
    }

    private NoticeSettings loadSettings(Connection connection, NoticeSettings defaults) throws SQLException {
        String sql = "SELECT prefix, interval_seconds, shuffle, console, sync_interval_minutes"
                + " FROM " + settingsTableSql + " WHERE id = 1";
        try (PreparedStatement statement = prepare(connection, sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (!resultSet.next()) {
                return defaults;
            }
            String prefix = resultSet.getString(1);
            Integer interval = nullableInt(resultSet, 2);
            Boolean shuffle = nullableBoolean(resultSet, 3);
            Boolean console = nullableBoolean(resultSet, 4);
            Integer syncMinutes = nullableInt(resultSet, 5);
            try {
                return new NoticeSettings(
                        prefix == null ? defaults.prefix() : prefix,
                        interval == null ? defaults.intervalSeconds() : interval,
                        shuffle == null ? defaults.shuffle() : shuffle,
                        console == null ? defaults.consoleOutput() : console,
                        syncMinutes == null ? defaults.syncIntervalMinutes() : syncMinutes
                );
            } catch (IllegalArgumentException exception) {
                throw new SQLException("PostgreSQL 설정 행이 올바르지 않습니다. id=1", exception);
            }
        }
    }

    private IndexedMessage findMessageByIndex(Connection connection, int index1Based) throws SQLException {
        if (index1Based < 1) {
            throw new IllegalArgumentException("번호는 1 이상의 정수여야 합니다.");
        }
        String sql = "SELECT id, message FROM " + messageTableSql
                + " ORDER BY id ASC LIMIT 1 OFFSET ? FOR UPDATE";
        try (PreparedStatement statement = prepare(connection, sql)) {
            statement.setInt(1, index1Based - 1);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalArgumentException("해당 번호의 공지가 없습니다: " + index1Based);
                }
                return new IndexedMessage(resultSet.getInt(1), resultSet.getString(2));
            }
        }
    }

    private void ensureSchema() throws SQLException {
        try (Connection connection = requireDataSource().getConnection()) {
            if (schemaExists(connection)) {
                return;
            }
            try (PreparedStatement statement = prepare(
                    connection,
                    "CREATE SCHEMA IF NOT EXISTS " + quote(settings.schema())
            )) {
                statement.execute();
            }
        }
    }

    private boolean schemaExists(Connection connection) throws SQLException {
        DatabaseMetaData metadata = connection.getMetaData();
        try (ResultSet schemas = metadata.getSchemas(null, settings.schema())) {
            return schemas.next();
        }
    }

    private void ensureMessageTableSchema() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS %s (
                    id INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
                    message TEXT NOT NULL,
                    prefix_override TEXT NULL
                )
                """.formatted(messageTableSql);
        executeSchemaStatement(sql);
        ensureColumn(messageTableSql, "prefix_override", "TEXT NULL");
    }

    private void ensureSettingsTableSchema() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS %s (
                    id INTEGER PRIMARY KEY,
                    prefix TEXT NULL,
                    interval_seconds INTEGER NULL,
                    shuffle BOOLEAN NULL,
                    console BOOLEAN NULL,
                    sync_interval_minutes INTEGER NULL
                )
                """.formatted(settingsTableSql);
        executeSchemaStatement(sql);
        ensureColumn(settingsTableSql, "prefix", "TEXT NULL");
        ensureColumn(settingsTableSql, "interval_seconds", "INTEGER NULL");
        ensureColumn(settingsTableSql, "shuffle", "BOOLEAN NULL");
        ensureColumn(settingsTableSql, "console", "BOOLEAN NULL");
        ensureColumn(settingsTableSql, "sync_interval_minutes", "INTEGER NULL");
    }

    private void executeSchemaStatement(String sql) throws SQLException {
        try (Connection connection = requireDataSource().getConnection();
             PreparedStatement statement = prepare(connection, sql)) {
            statement.execute();
        }
    }

    private void ensureColumn(String qualifiedTable, String column, String definition) throws SQLException {
        String sql = "ALTER TABLE " + qualifiedTable + " ADD COLUMN IF NOT EXISTS "
                + quote(column) + " " + definition;
        executeSchemaStatement(sql);
    }

    private String jdbcUrl() {
        return "jdbc:postgresql://" + settings.host() + ":" + settings.port() + "/" + settings.database()
                + "?connectTimeout=" + timeoutSeconds(settings.connectTimeoutMs())
                + "&socketTimeout=" + timeoutSeconds(settings.socketTimeoutMs())
                + "&sslmode=" + settings.sslMode()
                + "&tcpKeepAlive=true"
                + "&ApplicationName=Notice";
    }

    private HikariDataSource requireDataSource() throws SQLException {
        HikariDataSource current = dataSource;
        if (current == null || current.isClosed()) {
            throw new SQLException("PostgreSQL 저장소가 초기화되지 않았습니다.");
        }
        return current;
    }

    private <T> T inTransaction(boolean readOnly, SqlWork<T> work) throws SQLException {
        try (Connection connection = requireDataSource().getConnection()) {
            connection.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            connection.setReadOnly(readOnly);
            connection.setAutoCommit(false);
            try {
                T result = work.execute(connection);
                connection.commit();
                return result;
            } catch (SQLException | RuntimeException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackFailure) {
                    exception.addSuppressed(rollbackFailure);
                }
                throw exception;
            }
        }
    }

    private static PreparedStatement prepare(Connection connection, String sql) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
        return statement;
    }

    private static void bindSettings(PreparedStatement statement, NoticeSettings settings) throws SQLException {
        statement.setString(1, settings.prefix());
        statement.setInt(2, settings.intervalSeconds());
        statement.setBoolean(3, settings.shuffle());
        statement.setBoolean(4, settings.consoleOutput());
        statement.setInt(5, settings.syncIntervalMinutes());
    }

    private static Integer nullableInt(ResultSet resultSet, int index) throws SQLException {
        int value = resultSet.getInt(index);
        return resultSet.wasNull() ? null : value;
    }

    private static Boolean nullableBoolean(ResultSet resultSet, int index) throws SQLException {
        boolean value = resultSet.getBoolean(index);
        return resultSet.wasNull() ? null : value;
    }

    private static void requireSingleRow(int updatedRows) throws SQLException {
        if (updatedRows != 1) {
            throw new SQLException("예상한 행을 변경하지 못했습니다. changedRows=" + updatedRows);
        }
    }

    private static void requireMessageCountWithinLimit(int size) {
        if (size > NoticeConfiguration.MAX_MESSAGES) {
            throw new IllegalArgumentException(
                    "PostgreSQL 공지는 " + NoticeConfiguration.MAX_MESSAGES + "개를 초과할 수 없습니다."
            );
        }
    }

    private static int timeoutSeconds(int timeoutMs) {
        return Math.max(1, (timeoutMs + 999) / 1_000);
    }

    private static String qualifiedName(String schema, String table) {
        return quote(schema) + "." + quote(table);
    }

    private static String quote(String identifier) {
        return "\"" + identifier + "\"";
    }

    private static void loadDriver() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException exception) {
            throw new SQLException("PostgreSQL JDBC 드라이버를 찾을 수 없습니다.", exception);
        }
    }

    @FunctionalInterface
    private interface SqlWork<T> {
        T execute(Connection connection) throws SQLException;
    }

    private record IndexedMessage(int id, String message) {
    }
}
