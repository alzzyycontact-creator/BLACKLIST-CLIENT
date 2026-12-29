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
    @Test void allThemesRoundTripWithDistinctColors() {
        int oldAccent = Theme.accent, oldSecondary = Theme.secondary;
        try {
            var accents = new java.util.HashSet<Integer>();
            for (var theme : BlacklistGuiTheme.values()) {
                var prefs = new MenuPreferences(); theme.apply(prefs);
                prefs.eclipseFollowMouse = false; prefs.eclipsePlayerPreview = false;
                var loaded = MenuPreferences.load(prefs.save());
                assertEquals(theme.label(), loaded.clickGuiTheme);
                assertFalse(loaded.eclipseFollowMouse); assertFalse(loaded.eclipsePlayerPreview);
                assertEquals(theme.accent(), Theme.accent);
                assertTrue(accents.add(theme.accent()));
                assertNotEquals(theme.colors(false).window(), theme.colors(true).window());
                assertNotEquals(theme.colors(false).text(), theme.colors(false).card());
            }
        } finally { Theme.accent = oldAccent; Theme.secondary = oldSecondary; }
    }
    @Test void unknownThemeFallsBackSafely() {
        var json = new JsonObject(); json.addProperty("clickGuiTheme", "not-a-theme");
        assertEquals("BlackList Violet", MenuPreferences.load(json).clickGuiTheme);
        assertEquals(BlacklistGuiTheme.VIOLET, BlacklistGuiTheme.named(null));
    }
}
