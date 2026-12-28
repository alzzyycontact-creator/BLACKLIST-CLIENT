package com.blacklist.config;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MainMenuPreferencesTest {
    @Test void draggedShortcutSurvivesPreferencesRoundTrip() {
        var prefs = new MenuPreferences();
        prefs.mainMenuDonutX = .37; prefs.mainMenuDonutY = .61;
        var restored = MenuPreferences.load(prefs.save());
        assertEquals(.37, restored.mainMenuDonutX);
        assertEquals(.61, restored.mainMenuDonutY);
    }
    @Test void shortcutCoordinatesAreBounded() {
        var json = new MenuPreferences().save();
        json.addProperty("mainMenuDonutX", -50);
        json.addProperty("mainMenuDonutY", 500);
        var restored = MenuPreferences.load(json);
        assertEquals(0, restored.mainMenuDonutX);
        assertEquals(1, restored.mainMenuDonutY);
    }
}
