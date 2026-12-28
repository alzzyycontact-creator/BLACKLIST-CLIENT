package com.blacklist.config;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class StorageEspMigrationTest {
    @Test void mergesOnceAndArchivesUnsupportedLegacyHueWithoutGuessing() {
        JsonObject modules = new JsonObject(), old = new JsonObject(), settings = new JsonObject();
        old.addProperty("enabled", true); old.addProperty("keybind", 45);
        settings.addProperty("Range", 8); settings.addProperty("Max boxes", 1024);
        settings.addProperty("Fill opacity", 12); settings.addProperty("Fill", false);
        settings.addProperty("Outline", 1); settings.addProperty("Chest color", .12);
        old.add("settings", settings); modules.add("Storage ESP bf", old);
        StorageEspMigration.apply(modules);
        var now = modules.getAsJsonObject("StorageESP");
        assertFalse(modules.has("Storage ESP bf"));
        assertTrue(now.get("enabled").getAsBoolean());
        assertEquals(45, now.get("keybind").getAsInt());
        assertEquals(16, now.getAsJsonObject("settings").get("Range").getAsDouble());
        assertEquals(512, now.getAsJsonObject("settings").get("Max Blocks").getAsDouble());
        assertEquals("Corners", now.getAsJsonObject("settings").get("Mode").getAsString());
        assertEquals(.12, now.getAsJsonObject("settings").get("Fill Opacity").getAsDouble());
        assertEquals(old, now.getAsJsonObject("legacySettings").get("Storage ESP bf"));
        var once = modules.deepCopy(); StorageEspMigration.apply(modules); assertEquals(once, modules);
    }
    @Test void explicitOriginalSettingsAndDisabledStateWinOverTheDuplicate() {
        JsonObject modules = new JsonObject(), original = new JsonObject(), settings = new JsonObject(), old = new JsonObject();
        original.addProperty("enabled", false); settings.addProperty("Range", 96); original.add("settings", settings);
        old.addProperty("enabled", true); JsonObject legacy = new JsonObject();legacy.addProperty("Range", 32);old.add("settings",legacy);
        modules.add("StorageESP", original);modules.add("Storage ESP bf",old);
        StorageEspMigration.apply(modules);
        assertFalse(original.get("enabled").getAsBoolean());assertEquals(96,settings.get("Range").getAsInt());
    }
}
