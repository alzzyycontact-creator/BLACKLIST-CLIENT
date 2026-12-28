package com.blacklist.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FinderConfigMigrationTest {
    @Test void normalizesOnlyKnownFieldsAndKeepsOriginalValues() {
        JsonObject modules = JsonParser.parseString("""
                {"Cave Analyzer":{"settings":{"Max Y":400,"Color":"#8044AAFF","Range":123}},
                 "New Chunks":{"settings":{"Fill Opacity":300}}}
                """).getAsJsonObject();
        FinderConfigMigration.apply(modules);
        assertEquals(320, modules.getAsJsonObject("Cave Analyzer").getAsJsonObject("settings").get("Max Y").getAsInt());
        assertEquals((int)0x8044AAFFL, modules.getAsJsonObject("Cave Analyzer").getAsJsonObject("settings").get("Color").getAsInt());
        assertEquals(400, modules.getAsJsonObject("Cave Analyzer").getAsJsonObject("legacySettings").get("Max Y").getAsInt());
        assertEquals(123, modules.getAsJsonObject("Cave Analyzer").getAsJsonObject("settings").get("Range").getAsInt());
        assertEquals(255, modules.getAsJsonObject("New Chunks").getAsJsonObject("settings").get("Fill Opacity").getAsInt());
        String once = modules.toString(); FinderConfigMigration.apply(modules);
        assertEquals(once, modules.toString());
    }
    @Test void ambiguousColorFormatsAndUnrelatedSettingsAreNotGuessed() {
        JsonObject modules = JsonParser.parseString("""
                {"Cave Analyzer":{"settings":{"Max Y":-60,"Color":"0.78"}},
                 "Unrelated":{"settings":{"Fill Opacity":300}}}
                """).getAsJsonObject();
        String before = modules.toString(); FinderConfigMigration.apply(modules);
        assertEquals(before, modules.toString());
    }
}
