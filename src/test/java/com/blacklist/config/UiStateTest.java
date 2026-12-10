package com.blacklist.config;
import org.junit.jupiter.api.Test;
import com.google.gson.JsonObject;
import static org.junit.jupiter.api.Assertions.*;
class UiStateTest {
    @Test void restoresCurrentAndLegacyPages() {
        assertEquals("Modules", UiState.restorePage("Modules"));
        assertEquals("Settings", UiState.restorePage("Appearance"));
        assertEquals("Configs", UiState.restorePage("Cloud"));
        assertEquals("Modules", UiState.restorePage(null));
    }
    @Test void restoresAllGuiCategoriesFromProfile() {
        for (String category : new String[]{"FAVORITES", "BOTS", "BASE_FINDING", "COSMETICS", "VISUALS"}) {
            JsonObject profile = new JsonObject();
            profile.addProperty("category", category);
            UiState.load(profile);
            assertEquals(category, UiState.category);
        }
        assertEquals("RENDER", UiState.restoreCategory("WORLD"));
        assertEquals("RENDER", UiState.restoreCategory("unknown"));
    }
}
