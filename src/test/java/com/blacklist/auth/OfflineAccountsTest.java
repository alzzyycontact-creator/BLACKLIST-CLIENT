package com.blacklist.auth;
import com.blacklist.account.OfflineAccounts;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class OfflineAccountsTest {
    @Test void validatesAndGeneratesStableVanillaOfflineIdentity() {
        assertTrue(OfflineAccounts.valid("Player_123"));
        assertFalse(OfflineAccounts.valid("a b"));
        assertFalse(OfflineAccounts.valid("abcdefghijklmnopq"));
        assertEquals(java.util.UUID.nameUUIDFromBytes("OfflinePlayer:Player_123".getBytes(java.nio.charset.StandardCharsets.UTF_8)), OfflineAccounts.uuid("Player_123"));
        assertThrows(IllegalArgumentException.class, () -> OfflineAccounts.uuid("!"));
    }
}
