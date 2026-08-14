package com.playcity.notice.storage;

import com.playcity.notice.NoticeConfiguration;
import com.playcity.notice.NoticeSettings;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.Collections;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PostgresMessageStoreTest {
    private static final NoticeSettings DEFAULTS = new NoticeSettings("[Notice]", 30, false, false, 10);

    @Test
    void rejectsOversizedMigrationBeforeOpeningAConnection() {
        try (PostgresMessageStore store = new PostgresMessageStore(
                Logger.getLogger("PostgresMessageStoreTest"), settings()
        )) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> store.migrateMessages(
                            Collections.nCopies(NoticeConfiguration.MAX_MESSAGES + 1, "message"),
                            true
                    )
            );
        }
    }

    @Test
    void rejectsReadsBeforeInitialization() {
        try (PostgresMessageStore store = new PostgresMessageStore(
                Logger.getLogger("PostgresMessageStoreTest"), settings()
        )) {
            SQLException failure = assertThrows(SQLException.class, () -> store.loadState(DEFAULTS));
            assertEquals("PostgreSQL 저장소가 초기화되지 않았습니다.", failure.getMessage());
        }
    }

    private static PostgresSettings settings() {
        return new PostgresSettings(
                "localhost", 5432, "notice", "public", "notice_messages", "notice_settings",
                "notice", "", "prefer", 5_000, 10_000, 2
        );
    }
}
