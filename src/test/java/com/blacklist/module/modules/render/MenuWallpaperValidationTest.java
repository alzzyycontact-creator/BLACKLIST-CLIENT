package com.blacklist.module.modules.render;

import java.io.IOException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MenuWallpaperValidationTest {
    @Test void rejectsTraversalAndUnsupportedNames() {
        for (String name : new String[]{"../a.png", "a/b.png", "C:\\a.jpg", ".hidden.png", "a.gif", "x\n.png", ""}) assertFalse(MenuWallpaper.validImageFile(name), name);
        assertTrue(MenuWallpaper.validImageFile("BlackList Violet.PNG"));
        assertTrue(MenuWallpaper.validImageFile("wallpaper.jpeg"));
    }
    @Test void checksMagicBytesNotJustFileExtension() throws Exception {
        assertEquals(MenuWallpaper.ImageFormat.PNG, MenuWallpaper.format(new byte[]{(byte)137,80,78,71,13,10,26,10}));
        assertEquals(MenuWallpaper.ImageFormat.JPEG, MenuWallpaper.format(new byte[]{(byte)255,(byte)216,(byte)255}));
        assertThrows(IOException.class, () -> MenuWallpaper.format(new byte[]{1,2,3}));
    }
    @Test void enforcesMemoryAndPixelLimits() throws Exception {
        MenuWallpaper.validateSize(1_000_000,1920,1080);
        assertThrows(IOException.class, () -> MenuWallpaper.validateSize(67_108_865,1,1));
        assertThrows(IOException.class, () -> MenuWallpaper.validateSize(100,8193,1));
        assertThrows(IOException.class, () -> MenuWallpaper.validateSize(100,8192,8192));
        assertThrows(IOException.class, () -> MenuWallpaper.validateSize(100,0,5));
    }
}
