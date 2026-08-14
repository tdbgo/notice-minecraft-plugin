package com.playcity.notice.storage;

import com.playcity.notice.NoticeSettings;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CompletionException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MariaDbStorageControllerTest {
    private static final NoticeSettings DEFAULTS = new NoticeSettings("[Notice]", 30, false, false, 10);

    @Test
    void rejectsOperationsBeforeConfigurationWithoutInvokingThem() {
        AtomicBoolean invoked = new AtomicBoolean(false);
        try (MariaDbStorageController controller = new MariaDbStorageController(
                Logger.getLogger("MariaDbStorageControllerTest")
        )) {
            CompletionException failure = assertThrows(
                    CompletionException.class,
                    () -> controller.execute(settings(), store -> {
                        invoked.set(true);
                        return null;
                    }).join()
            );

            assertInstanceOf(IllegalStateException.class, failure.getCause());
            assertFalse(invoked.get());
        }
    }

    @Test
    void rejectsConfigurationAfterControllerClosesWithoutConnecting() {
        MariaDbStorageController controller = new MariaDbStorageController(
                Logger.getLogger("MariaDbStorageControllerTest")
        );
        controller.close();

        CompletionException failure = assertThrows(
                CompletionException.class,
                () -> controller.configure(settings(), DEFAULTS).join()
        );
        assertInstanceOf(IllegalStateException.class, failure.getCause());
    }

    private static MariaDbSettings settings() {
        return new MariaDbSettings(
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
    }
}
