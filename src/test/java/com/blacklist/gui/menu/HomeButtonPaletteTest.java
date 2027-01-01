package com.blacklist.gui.menu;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HomeButtonPaletteTest {
    @Test void bothButtonKindsAndHighlightsFollowTheLiveAccent() {
        for (boolean primary : new boolean[]{false, true}) {
            for (boolean highlighted : new boolean[]{false, true}) {
                var purple = HomeButtonPalette.fromAccent(0xFF9B5CFF, primary, highlighted);
                var green = HomeButtonPalette.fromAccent(0xFF35D995, primary, highlighted);
                var orange = HomeButtonPalette.fromAccent(0xFFFF8A35, primary, highlighted);
                assertNotEquals(purple.fill(), green.fill());
                assertNotEquals(purple.rim(), green.rim());
                assertNotEquals(green.fill(), orange.fill());
                assertTrue(channel(green.fill(), 8) > channel(green.fill(), 16));
                assertTrue(channel(green.fill(), 8) > channel(green.fill(), 0));
                assertTrue(channel(orange.fill(), 16) > channel(orange.fill(), 8));
                assertTrue(channel(orange.fill(), 8) > channel(orange.fill(), 0));
                assertEquals(purple, HomeButtonPalette.fromAccent(0xFF9B5CFF, primary, highlighted),
                        "Returning to an accent must not retain a cached previous palette");
            }
        }
    }

    @Test void labelsRemainReadableForExtremeAndSaturatedAccents() {
        for (int accent : new int[]{0xFF000000, 0xFFFFFFFF, 0xFFFFFF00, 0xFF00FF00,
                0xFF00FFFF, 0xFFFF0000, 0xFF0000FF, 0xFFFF00FF, 0xFF9B5CFF}) {
            for (boolean primary : new boolean[]{false, true}) {
                for (boolean highlighted : new boolean[]{false, true}) {
                    var palette = HomeButtonPalette.fromAccent(accent, primary, highlighted);
                    assertTrue(HomeButtonPalette.contrast(palette.fill(), palette.label()) >= 4.5,
                            "Label contrast for " + Integer.toHexString(accent));
                    assertEquals(255, palette.fill() >>> 24);
                    assertEquals(255, palette.rim() >>> 24);
                    assertEquals(255, palette.lowerRim() >>> 24);
                }
            }
        }
    }

    @Test void hoverOrKeyboardFocusChangesThePaletteForBothKinds() {
        for (boolean primary : new boolean[]{false, true}) {
            var normal = HomeButtonPalette.fromAccent(0xFF35D995, primary, false);
            var highlighted = HomeButtonPalette.fromAccent(0xFF35D995, primary, true);
            assertNotEquals(normal.fill(), highlighted.fill());
            assertNotEquals(normal.rim(), highlighted.rim());
        }
    }

    @Test void transparentInputDoesNotMakeButtonsTransparent() {
        assertEquals(HomeButtonPalette.fromAccent(0xFF35D995, true, false),
                HomeButtonPalette.fromAccent(0x0035D995, true, false));
    }

    private static int channel(int color, int shift) { return (color >>> shift) & 255; }
}
