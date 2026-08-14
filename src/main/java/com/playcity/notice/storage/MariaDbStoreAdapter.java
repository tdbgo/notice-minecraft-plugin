package com.playcity.notice.storage;

import com.playcity.notice.NoticeEntry;
import com.playcity.notice.NoticeSettings;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

final class MariaDbStoreAdapter implements DatabaseStore {
    private final MariaDbMessageStore delegate;

    MariaDbStoreAdapter(MariaDbMessageStore delegate) {
        this.delegate = Objects.requireNonNull(delegate, "delegate");
    }

    @Override
    public boolean isReady() {
        return delegate.isReady();
    }

    @Override
    public void initialize() throws SQLException {
        delegate.initialize();
    }

    @Override
    public void ensureSettingsRowExists(NoticeSettings defaults) throws SQLException {
        delegate.ensureSettingsRowExists(defaults);
    }

    @Override
    public StoredNoticeState loadState(NoticeSettings defaults) throws SQLException {
        MariaDbMessageStore.StoredNoticeState state = delegate.loadState(defaults);
        return new StoredNoticeState(state.settings(), state.messages());
    }

    @Override
    public List<NoticeEntry> addMessage(String message, String prefixOverride) throws SQLException {
        return delegate.addMessage(message, prefixOverride);
    }

    @Override
    public List<NoticeEntry> setMessage(int index1Based, String message) throws SQLException {
        return delegate.setMessage(index1Based, message);
    }

    @Override
    public List<NoticeEntry> setMessagePrefix(int index1Based, String prefixOverride) throws SQLException {
        return delegate.setMessagePrefix(index1Based, prefixOverride);
    }

    @Override
    public RemovalResult removeMessage(int index1Based) throws SQLException {
        MariaDbMessageStore.RemovalResult result = delegate.removeMessage(index1Based);
        return new RemovalResult(result.removedMessage(), result.messages());
    }

    @Override
    public ClearResult clearMessages() throws SQLException {
        MariaDbMessageStore.ClearResult result = delegate.clearMessages();
        return new ClearResult(result.removedCount(), result.messages());
    }

    @Override
    public MigrationResult migrateMessages(List<String> messages, boolean replace) throws SQLException {
        MariaDbMessageStore.MigrationResult result = delegate.migrateMessages(messages, replace);
        return new MigrationResult(result.migratedCount(), result.messages());
    }

    @Override
    public void updateSettings(NoticeSettings updated) throws SQLException {
        delegate.updateSettings(updated);
    }

    @Override
    public void close() {
        delegate.close();
    }
}
