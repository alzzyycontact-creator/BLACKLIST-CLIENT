package com.blacklist.config;

import com.blacklist.render.BlacklistGuiTheme;
import com.blacklist.render.Theme;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BlacklistGuiPreferencesTest {
    @Test void onlyOneLayoutIsOfferedAndSaved() {
        assertEquals(java.util.List.of("BlackList"), MenuPreferences.CLICK_GUI_LAYOUTS);
        var prefs = new MenuPreferences();
        prefs.clickGuiLayout = "Classic Menu";
        assertEquals("BlackList", prefs.save().get("clickGuiLayout").getAsString());
    }
    @Test void everyLegacyOrUnknownLayoutMigratesWithoutResettingOtherPreferences() {
        for (String old : new String[]{"Classic", "Classic Menu", "Panel Menu", "Cillops Panels", "Liquid Glass", "Eclipse Menu", "garbage"}) {
            for (int revision : new int[]{0,1,2,3,99}) {
                var json = new JsonObject();
                json.addProperty("clickGuiLayout", old);
                json.addProperty("clickGuiLayoutRevision", revision);
                json.addProperty("clickGuiScale", 1.25);
                var prefs = MenuPreferences.load(json);
                assertEquals("BlackList", prefs.clickGuiLayout);
                assertEquals(1.25, prefs.clickGuiScale);
            }
        }
    }
    @Test void retiredPalettesMigrateToSingleIdentity() {
        assertEquals(java.util.List.of("BlackList Violet"), BlacklistGuiTheme.labels());
        assertEquals(1, BlacklistGuiTheme.values().length);
        for (String old : new String[]{"Midnight Blue", "Jade", "Ember", "BlackList Violet"}) {
            var json = new JsonObject();
            json.addProperty("clickGuiTheme",old);
            json.addProperty("clickGuiLight",true);
            json.addProperty("clickGuiGradient",true);
            json.addProperty("clickGuiBackdrop","Aurora");
            var prefs = MenuPreferences.load(json);
            assertEquals("BlackList Violet",prefs.clickGuiTheme);
            assertFalse(prefs.clickGuiLight); assertFalse(prefs.clickGuiGradient);
            assertEquals("None",prefs.clickGuiBackdrop);
            assertEquals("BlackList Violet",prefs.save().get("clickGuiTheme").getAsString());
        }
    }
    @Test void unknownThemeFallsBackSafely() {
        var json = new JsonObject(); json.addProperty("clickGuiTheme", "not-a-theme");
        assertEquals("BlackList Violet", MenuPreferences.load(json).clickGuiTheme);
        assertEquals(BlacklistGuiTheme.VIOLET, BlacklistGuiTheme.named(null));
    }
}
