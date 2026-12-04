package com.blacklist.module;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ModuleActivationTest {
    @Test void requiresEveryActivationPrerequisite() {
        assertTrue(Module.activationMask(true, true, true, true, true) == 31);
        assertFalse(Module.activationMask(true, true, false, true, true) == 31);
        assertFalse(Module.activationMask(true, true, true, false, false) == 31);
        assertFalse(Module.activationMask(true, true, true, true, false) == 31);
    }
}
