package com.playcity.notice.storage;

import com.playcity.notice.NoticeEntry;
import com.playcity.notice.NoticeSettings;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public interface DatabaseStore extends AutoCloseable {
    boolean isReady();

    void initialize() throws SQLException;

    void ensureSettingsRowExists(NoticeSettings defaults) throws SQLException;

    StoredNoticeState loadState(NoticeSettings defaults) throws SQLException;

    List<NoticeEntry> addMessage(String message, String prefixOverride) throws SQLException;

    List<NoticeEntry> setMessage(int index1Based, String message) throws SQLException;

    List<NoticeEntry> setMessagePrefix(int index1Based, String prefixOverride) throws SQLException;

    RemovalResult removeMessage(int index1Based) throws SQLException;

    ClearResult clearMessages() throws SQLException;

    MigrationResult migrateMessages(List<String> messages, boolean replace) throws SQLException;

    void updateSettings(NoticeSettings updated) throws SQLException;

    @Override
    void close();

    record StoredNoticeState(NoticeSettings settings, List<NoticeEntry> messages) {
        public StoredNoticeState {
            settings = Objects.requireNonNull(settings, "settings");
            messages = List.copyOf(messages);
        }
    }

    record RemovalResult(String removedMessage, List<NoticeEntry> messages) {
        public RemovalResult {
            messages = List.copyOf(messages);
        }
    }

    record ClearResult(int removedCount, List<NoticeEntry> messages) {
        public ClearResult {
            messages = List.copyOf(messages);
        }
    }

    record MigrationResult(int migratedCount, List<NoticeEntry> messages) {
        public MigrationResult {
            messages = List.copyOf(messages);
        }
    }
}
