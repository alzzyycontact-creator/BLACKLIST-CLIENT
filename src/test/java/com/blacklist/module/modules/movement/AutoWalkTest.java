package com.blacklist.module.modules.movement;

import net.minecraft.util.PlayerInput;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AutoWalkTest {
    @Test void createsForwardInputWithoutChangingOtherControls() {
        PlayerInput input = new PlayerInput(false, false, false, false, true, true, true);
        PlayerInput result = AutoWalk.forwardUnlessManual(input);
        assertTrue(result.forward());
        assertTrue(result.jump());
        assertTrue(result.sneak());
        assertTrue(result.sprint());
    }

    @Test void manualMovementHasPriority() {
        PlayerInput backwards = new PlayerInput(false, true, false, false, false, false, false);
        PlayerInput left = new PlayerInput(false, false, true, false, false, false, false);
        assertSame(backwards, AutoWalk.forwardUnlessManual(backwards));
        assertSame(left, AutoWalk.forwardUnlessManual(left));
    }
}
