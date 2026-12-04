package com.blacklist.module;

import com.blacklist.protection.ReleaseLicense;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ModuleActivationTest {
    @Test void requiresEveryActivationPrerequisite() {
        assertTrue(ReleaseLicense.activation(Module.activationMask(true, true, true, true, true)));
        assertFalse(ReleaseLicense.activation(Module.activationMask(true, true, false, true, true)));
        assertFalse(ReleaseLicense.activation(Module.activationMask(true, true, true, false, false)));
        assertFalse(ReleaseLicense.activation(Module.activationMask(true, true, true, true, false)));
    }
}
