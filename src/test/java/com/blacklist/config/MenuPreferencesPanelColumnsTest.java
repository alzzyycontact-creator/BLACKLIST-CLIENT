package com.blacklist.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Responsive Panel Menu keeps current positions and discards obsolete packing revisions. */
class MenuPreferencesPanelColumnsTest {
    @Test void roundTripsDraggedPanelColumns() {
        MenuPreferences saved = new MenuPreferences();
        saved.panelColumns.put("COMBAT", new int[]{120, 64});
        saved.panelColumns.put("MOVEMENT", new int[]{-40, 300});
        JsonObject json = saved.save();

        MenuPreferences loaded = MenuPreferences.load(json);
        assertArrayEquals(new int[]{120, 64}, loaded.panelColumns.get("COMBAT"));
        assertArrayEquals(new int[]{-40, 300}, loaded.panelColumns.get("MOVEMENT"));
        assertEquals(2, loaded.panelColumns.size());
    }

    @Test void ignoresUnknownCategoriesAndOutOfRangePositions() {
        JsonObject json = new JsonObject();
        JsonObject columns = new JsonObject();
        JsonArray valid = new JsonArray();
        valid.add(10);
        valid.add(20);
        columns.add("VISUALS", valid);
        JsonArray unknown = new JsonArray();
        unknown.add(1);
        unknown.add(2);
        columns.add("NOT_A_CATEGORY", unknown);
        JsonArray huge = new JsonArray();
        huge.add(999999);
        huge.add(0);
        columns.add("BOTS", huge);
        JsonArray wrongShape = new JsonArray();
        wrongShape.add(5);
        columns.add("MISC", wrongShape);
        json.add("panelColumns", columns);
        json.addProperty("panelColumnsRevision", MenuPreferences.PANEL_COLUMNS_REVISION);

        MenuPreferences loaded = MenuPreferences.load(json);
        assertArrayEquals(new int[]{10, 20}, loaded.panelColumns.get("VISUALS"));
        assertFalse(loaded.panelColumns.containsKey("NOT_A_CATEGORY"));
        assertFalse(loaded.panelColumns.containsKey("BOTS"));
        assertFalse(loaded.panelColumns.containsKey("MISC"));
    }

    @Test void missingOrOldRevisionRestoresDefaults() {
        JsonObject json = new JsonObject();
        JsonObject columns = new JsonObject();
        JsonArray pair = new JsonArray();
        pair.add(7);
        pair.add(8);
        columns.add("COMBAT", pair);
        json.add("panelColumns", columns);

        MenuPreferences loaded = MenuPreferences.load(json);
        assertTrue(loaded.panelColumns.isEmpty(), "columns without a revision field must be ignored");
        json.addProperty("panelColumnsRevision", 2);
        assertTrue(MenuPreferences.load(json).panelColumns.isEmpty(), "old single-row geometry must reset");
    }

    @Test void emptyPreferencesSaveWithoutPanelColumns() {
        JsonObject json = new MenuPreferences().save();
        assertTrue(json.has("panelColumns"));
        assertTrue(json.getAsJsonObject("panelColumns").isEmpty());
        assertTrue(MenuPreferences.load(json).panelColumns.isEmpty());
    }
}
