package com.blacklist.config;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class UiStateTest {
    @Test void restoresCurrentAndLegacyPages() {
        assertEquals("Modules", UiState.restorePage("Modules"));
        assertEquals("Settings", UiState.restorePage("Appearance"));
        assertEquals("Configs", UiState.restorePage("Cloud"));
        assertEquals("Modules", UiState.restorePage(null));
    }
}
