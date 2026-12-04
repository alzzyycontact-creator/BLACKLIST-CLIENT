package com.blacklist.render;

import com.blacklist.module.modules.render.CustomCrosshair;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CrosshairMigrationTest {
    @Test void oldStarPresetsBecomeCross() {
        assertFalse(CustomCrosshair.SHAPES.contains("Hex Star"));
        assertFalse(CustomCrosshair.SHAPES.contains("Star"));
        for (String old : new String[]{"Hex Star", "Star of David", "Star"}) {
            JsonObject settings = new JsonObject();
            settings.addProperty("Style", old);
            CustomCrosshair.migrate(settings);
            assertEquals("Cross", settings.get("Style").getAsString());
        }
    }
}
