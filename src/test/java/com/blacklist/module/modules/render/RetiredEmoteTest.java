package com.blacklist.module.modules.render;

import com.blacklist.config.SettingValues;
import com.google.gson.JsonPrimitive;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RetiredEmoteTest {
    @Test void oldSlotsAndIdleSettingsMigrateWithoutReturningTheRetiredChoice() {
        var slot = new Emotes.SlotSetting("Slot", "", "Sad");
        var idle = new Emotes.SlotSetting("Idle", "", "Sad", new String[]{"Sad", "Floss"});
        assertEquals("Empty", SettingValues.decode(slot, new JsonPrimitive("Ride"), true));
        assertEquals("Sad", SettingValues.decode(idle, new JsonPrimitive("Ride"), true));
        assertEquals("Floss", SettingValues.decode(slot, new JsonPrimitive("Floss"), true));
        assertFalse(slot.getModes().contains("Ride"));
    }
}
