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

    @Test void invalidSceneJsonIsIgnoredWithoutLosingOtherSlots() {
        UiState.load(new JsonObject());
        UiState.positions.put("armor", new UiState.Position(.1, .1));
        HudScenes.capture(1);
        JsonObject valid = HudScenes.save();
        JsonObject scene = new JsonObject();
        scene.addProperty("hud", "not-an-object");
        scene.add("hudStyles", new JsonObject());
        JsonObject all = new JsonObject();
        all.add("2", scene);
        HudScenes.load(all);
        assertFalse(HudScenes.exists(1), "loading a profile must replace the previous scenes");
        HudScenes.load(valid);
        assertTrue(HudScenes.apply(1));
        assertEquals(new UiState.Position(.1, .1), UiState.positions.get("armor"));
        assertFalse(HudScenes.exists(2));
        JsonObject empty = new JsonObject();
        HudScenes.load(empty);
        assertFalse(HudScenes.exists(1));
    }
}
