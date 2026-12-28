package com.blacklist.gui;

import com.blacklist.config.MenuPreferences;
import com.blacklist.config.UiState;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CategoryReviewTest {
    private static final class Named extends Module {
        Named(String name, Category category) { super(name, "test", category, -1); }
    }
    @Test void searchNeverBypassesCategoryMembership() {
        var prefs = new MenuPreferences();
        var module = new Named("Sword Models", Category.RENDER);
        assertEquals(ModuleCategory.COSMETICS, ModuleCategory.of(module));
        assertTrue(ModuleCategory.COSMETICS.matches(module, "sword", prefs));
        for (var category : ModuleCategory.values()) {
            if (category == ModuleCategory.COSMETICS || category == ModuleCategory.FAVORITES) continue;
            assertFalse(category.matches(module, "sword", prefs), category.name());
        }
        assertFalse(ModuleCategory.FAVORITES.matches(module, "sword", prefs));
    }
    @Test void worldEffectsBelongInVisualsNotCosmetics() {
        for (String name : java.util.List.of("Fog", "CustomSky", "WorldColor", "TimeChanger", "Motion Blur"))
            assertEquals(ModuleCategory.VISUALS, ModuleCategory.of(new Named(name, Category.RENDER)), name);
        assertThrows(IllegalArgumentException.class, () -> ModuleCategory.valueOf("ACTIVE"));
    }
    @Test void obsoleteFinderCategoryRestoresWithoutLosingDestination() {
        assertEquals(ModuleCategory.BASE_FINDING, ModuleCategory.restore("ORIGINAL_TWO"));
        assertEquals("BASE_FINDING", UiState.restoreCategory("ORIGINAL_TWO"));
        assertEquals("DONUTSMP", UiState.restoreCategory("DONUTSMP"));
        assertEquals("VISUALS", UiState.restoreCategory("ACTIVE"));
        assertThrows(IllegalArgumentException.class, () -> ModuleCategory.valueOf("ORIGINAL_TWO"));
    }
}
