package com.playcity.notice.storage;

import com.playcity.notice.NoticeConfiguration;
import com.playcity.notice.NoticeSettings;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.Collections;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MariaDbMessageStoreTest {
    private static final NoticeSettings DEFAULTS = new NoticeSettings("[Notice]", 30, false, false, 10);

    @Test
    void rejectsOversizedMigrationBeforeOpeningAConnection() {
        MariaDbSettings settings = new MariaDbSettings(
                "localhost",
                3306,
                "notice",
                "notice_messages",
                "notice_settings",
                "notice",
                "",
                false,
                "disable",
                5_000,
                10_000,
                2
        );

        try (MariaDbMessageStore store = new MariaDbMessageStore(
                Logger.getLogger("MariaDbMessageStoreTest"),
                settings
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
        MariaDbSettings settings = new MariaDbSettings(
                "localhost",
                3306,
                "notice",
                "notice_messages",
                "notice_settings",
                "notice",
                "",
                false,
                "disable",
                5_000,
                10_000,
                2
        );

        try (MariaDbMessageStore store = new MariaDbMessageStore(
                Logger.getLogger("MariaDbMessageStoreTest"),
                settings
        )) {
            SQLException failure = assertThrows(SQLException.class, () -> store.loadState(DEFAULTS));
            assertEquals("MariaDB 저장소가 초기화되지 않았습니다.", failure.getMessage());
        }
    }
}
