package com.blacklist.gui;

import com.blacklist.config.HudScenes;
import com.blacklist.config.UiState;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HudSceneHistoryTest {
    @Test void snapshotRestoresSavedScenesAsWellAsCurrentPlacement() {
        UiState.load(new JsonObject());
        UiState.positions.put("info", new UiState.Position(.2, .4));
        HudScenes.capture(1);
        HudWorkspace.Snapshot before = HudWorkspace.Snapshot.capture();
        UiState.positions.put("info", new UiState.Position(.7, .8));
        HudScenes.capture(1);
        assertNotEquals(before, HudWorkspace.Snapshot.capture());
        before.restore();
        UiState.positions.clear();
        assertTrue(HudScenes.apply(1));
        assertEquals(new UiState.Position(.2, .4), UiState.positions.get("info"));
    }
}
