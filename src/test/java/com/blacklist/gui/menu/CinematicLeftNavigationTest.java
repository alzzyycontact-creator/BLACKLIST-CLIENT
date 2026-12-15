package com.blacklist.gui.menu;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CinematicLeftNavigationTest {
    @Test void screenshotReferenceKeepsBrandAndControlsInTheirOwnBands() {
        var layout = CinematicLayout.calculate(784,442);
        assertTrue(Math.abs(layout.navigation(0).y() - 144) <= 4);
        assertTrue(Math.abs(layout.navigation(5).y() - 315) <= 5);
        assertTrue(layout.title().y() + layout.title().height() < layout.navigation(0).y());
    }
    @Test void navigationAndLogoAreLeftAlignedAndStayWithinViewport() {
        for (int w : new int[]{320, 480, 784, 1280, 1920}) for (int h : new int[]{200, 300, 442, 720, 1080}) {
            var layout = CinematicLayout.calculate(w, h);
            var logo = layout.logo();
            var first = layout.navigation(0);
            assertEquals(first.x(), logo.x());
            assertTrue(first.x() < w / 4);
            for (int i = 0; i < 6; i++) {
                var box = layout.navigation(i);
                assertEquals(first.x(), box.x());
                assertTrue(box.x() >= 0 && box.x() + box.width() <= w);
                assertTrue(box.y() >= 0 && box.y() + box.height() <= h);
                if (i > 0) assertFalse(box.intersects(layout.navigation(i - 1)));
            }
        }
    }
}
