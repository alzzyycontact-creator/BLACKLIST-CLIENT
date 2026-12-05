package com.blacklist.config;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HudScenesTest {
    @Test void snapshotsAreCopiedPersistedAndProfileScoped() {
        UiState.load(new JsonObject());
        UiState.positions.put("info", new UiState.Position(.2, .4));
        UiState.hudStyles.put("info", new UiState.HudStyle(1.5, true, "watermark"));
        HudScenes.capture(1);
        UiState.positions.clear(); UiState.hudStyles.clear();
        HudScenes.capture(2);
        JsonObject saved = UiState.save();
        UiState.load(saved);
        assertTrue(HudScenes.apply(1));
        assertEquals(new UiState.Position(.2, .4), UiState.positions.get("info"));
        assertEquals(new UiState.HudStyle(1.5, true, "watermark"), UiState.hudStyles.get("info"));
        assertTrue(HudScenes.apply(2));
        assertTrue(UiState.positions.isEmpty());
        assertFalse(HudScenes.apply(3));
        UiState.load(new JsonObject());
        assertFalse(HudScenes.exists(1));
    }
}
