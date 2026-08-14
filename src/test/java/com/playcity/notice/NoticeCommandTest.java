package com.playcity.notice;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NoticeCommandTest {
    @Test
    void slicesLongNoticeListsIntoTenItemPages() {
        assertEquals(
                new NoticeCommand.PageSlice(1, 1, 0, 0),
                NoticeCommand.pageSlice(0, 1)
        );
        assertEquals(
                new NoticeCommand.PageSlice(1, 3, 0, 10),
                NoticeCommand.pageSlice(25, 1)
        );
        assertEquals(
                new NoticeCommand.PageSlice(3, 3, 20, 25),
                NoticeCommand.pageSlice(25, 3)
        );
    }

    @Test
    void rejectsPagesOutsideTheAvailableRange() {
        assertThrows(IllegalArgumentException.class, () -> NoticeCommand.pageSlice(25, 0));
        assertThrows(IllegalArgumentException.class, () -> NoticeCommand.pageSlice(25, 4));
    }

    @Test
    void requiresAnExplicitConfirmationToken() {
        assertEquals(
                NoticeCommand.ConfirmationState.PREVIEW,
                NoticeCommand.confirmationState(new String[]{"clear"}, 1)
        );
        assertEquals(
                NoticeCommand.ConfirmationState.CONFIRMED,
                NoticeCommand.confirmationState(new String[]{"clear", "CONFIRM"}, 1)
        );
        assertEquals(
                NoticeCommand.ConfirmationState.INVALID,
                NoticeCommand.confirmationState(new String[]{"clear", "yes"}, 1)
        );
        assertEquals(
                NoticeCommand.ConfirmationState.PREVIEW,
                NoticeCommand.confirmationState(new String[]{"migrate", "replace"}, 2)
        );
        assertEquals(
                NoticeCommand.ConfirmationState.CONFIRMED,
                NoticeCommand.confirmationState(new String[]{"migrate", "replace", "confirm"}, 2)
        );
    }
}
