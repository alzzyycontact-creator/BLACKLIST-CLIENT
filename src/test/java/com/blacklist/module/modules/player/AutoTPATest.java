package com.blacklist.module.modules.player;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AutoTPATest {
    @Test void permitsOnlyMinecraftNamesAndRejectsInjectedCommands() {
        assertTrue(AutoTPA.validTarget("Player_123"));
        assertTrue(AutoTPA.validTarget("a"));
        assertFalse(AutoTPA.validTarget(""));
        assertFalse(AutoTPA.validTarget("a b"));
        assertFalse(AutoTPA.validTarget("a\n/pay"));
        assertFalse(AutoTPA.validTarget("12345678901234567"));
        assertFalse(AutoTPA.validTarget(null));
    }
}
