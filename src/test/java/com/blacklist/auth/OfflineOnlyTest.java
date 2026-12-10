package com.blacklist.auth;

import com.blacklist.account.OfflineAccounts;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OfflineOnlyTest {
    @Test void disabledAccountAndLicenseImplementationsAreAbsent() {
        for (String name : new String[] {
                "com.blacklist.account.AccountVault", "com.blacklist.account.SystemAccountProtection",
                "com.blacklist.account.MicrosoftAccounts", "com.blacklist.auth.AuthScreen",
                "com.blacklist.auth.CredentialProtection", "com.blacklist.auth.HwidUtil",
                "com.blacklist.protection.ReleaseLicense" }) {
            assertThrows(ClassNotFoundException.class, () -> Class.forName(name), name);
        }
    }
    @Test void offlineNameValidationRemainsAvailable() {
        assertTrue(OfflineAccounts.valid("Test_Player"));
        assertFalse(OfflineAccounts.valid("bad name"));
        assertEquals(java.util.UUID.nameUUIDFromBytes("OfflinePlayer:Test_Player".getBytes(java.nio.charset.StandardCharsets.UTF_8)), OfflineAccounts.uuid("Test_Player"));
    }
}
