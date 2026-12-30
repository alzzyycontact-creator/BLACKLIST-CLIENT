package com.blacklist.gui;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SelectedGuiLayoutTest {
    @Test void workspaceAndFinalDrawerStayInsideEverySupportedViewport() {
        for (int width : new int[]{320, 426, 640, 854, 1280, 1920}) {
            for (int height : new int[]{200, 240, 400, 600, 1080}) {
                var f = SelectedGuiLayout.frame(width, height);
                assertTrue(f.x() >= 0 && f.y() >= 0);
                assertTrue(f.x() + f.width() <= width);
                assertTrue(f.y() + f.height() <= height);
                assertTrue(f.contentWidth() > 0 && f.contentHeight() > 0);
                var d = SelectedGuiLayout.drawer(f, 1);
                assertTrue(d.x() >= f.contentX());
                assertEquals(f.contentX() + f.contentWidth(), d.x() + d.width());
                assertTrue(d.width() >= Math.min(260, f.contentWidth()));
                assertTrue(d.listWidth() >= 0);
            }
        }
    }
    @Test void listCompressesAsDrawerSlidesLeftAndClampsProgress() {
        var f = SelectedGuiLayout.frame(1280,800);
        int lastX = Integer.MAX_VALUE, lastList = Integer.MAX_VALUE;
        for (int i=0;i<=100;i++) {
            var d = SelectedGuiLayout.drawer(f,i/100.0);
            assertTrue(d.x() <= lastX); assertTrue(d.listWidth() <= lastList);
            lastX=d.x(); lastList=d.listWidth();
        }
        assertEquals(SelectedGuiLayout.drawer(f,0),SelectedGuiLayout.drawer(f,-1));
        assertEquals(SelectedGuiLayout.drawer(f,1),SelectedGuiLayout.drawer(f,2));
    }
}
