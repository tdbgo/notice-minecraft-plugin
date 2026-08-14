package com.playcity.notice.storage;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StorageMethodTest {
    @Test
    void acceptsDocumentedAliases() {
        assertEquals(StorageMethod.YAML, StorageMethod.parse(null));
        assertEquals(StorageMethod.YAML, StorageMethod.parse("config"));
        assertEquals(StorageMethod.MARIADB, StorageMethod.parse("MariaDB"));
        assertEquals(StorageMethod.MARIADB, StorageMethod.parse("mysql"));
        assertEquals(StorageMethod.POSTGRESQL, StorageMethod.parse("postgresql"));
        assertEquals(StorageMethod.POSTGRESQL, StorageMethod.parse("postgres"));
        assertEquals(StorageMethod.POSTGRESQL, StorageMethod.parse("pgdb"));
    }

    @Test
    void rejectsUnknownStorageInsteadOfSilentlyFallingBack() {
        assertThrows(IllegalArgumentException.class, () -> StorageMethod.parse("redis"));
    }
}
