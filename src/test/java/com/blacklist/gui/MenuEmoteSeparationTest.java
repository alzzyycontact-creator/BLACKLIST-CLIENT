package com.blacklist.gui;
import com.blacklist.gui.menu.MenuEmoteCatalog;
import com.blacklist.gui.menu.MenuEmotePreview;
import com.blacklist.render.emote.EmoteCatalog;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class MenuEmoteSeparationTest {
    @Test void worldOnlyEmotesCannotBeSelectedInMenu() {
        assertNotNull(EmoteCatalog.find("Maybach Bounce"));
        assertFalse(MenuEmoteCatalog.ENTRIES.contains(EmoteCatalog.find("Maybach Bounce")));
        MenuEmotePreview.select(EmoteCatalog.find("Maybach Bounce"));
        assertNull(MenuEmotePreview.selected());
    }
}
