package com.blacklist.config;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SusChunkScanHeightMigrationTest {
    private static JsonObject config(int susY, int baseY) {
        JsonObject root = new JsonObject();
        JsonObject modules = new JsonObject();
        root.add("modules", modules);
        addModule(modules, "SusChunkFinder", susY);
        addModule(modules, "Base Finder", baseY);
        return root;
    }

    private static void addModule(JsonObject modules, String name, int maxY) {
        JsonObject module = new JsonObject();
        JsonObject settings = new JsonObject();
        settings.addProperty("Max Scan Y", maxY);
        module.add("settings", settings);
        modules.add(name, module);
    }

    private static int maxY(JsonObject root, String name) {
        return root.getAsJsonObject("modules").getAsJsonObject(name)
                .getAsJsonObject("settings").get("Max Scan Y").getAsInt();
    }

    @Test void preservesExtendedSusRangeAndExistingBaseLimit() {
        JsonObject normalized = GameplayConfigMigration.normalize(config(80, 80));
        assertEquals(80, maxY(normalized, "SusChunkFinder"));
        assertEquals(60, maxY(normalized, "Base Finder"));
        assertEquals(80, maxY(GameplayConfigMigration.normalize(normalized), "SusChunkFinder"));
    }

    @Test void retainsCustomLowerValueAndClampsLegacyHigherValue() {
        assertEquals(48, maxY(GameplayConfigMigration.normalize(config(48, 60)), "SusChunkFinder"));
        assertEquals(80, maxY(GameplayConfigMigration.normalize(config(100, 60)), "SusChunkFinder"));
    }
}
