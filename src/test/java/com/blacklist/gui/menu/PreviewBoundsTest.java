package com.blacklist.gui.menu;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PreviewBoundsTest {
    @Test void wideWingsFitInsideNarrowStage() {
        for(int width:new int[]{90,180,320,640}) {
            float scale=PreviewBounds.scale(width,720,4,5,0);
            assertTrue(scale*10.45<=width+.01);
            assertTrue(scale*4<=720);
        }
    }
    @Test void companionsAndTallModelsReduceScale() {
        float normal=PreviewBounds.scale(400,700,4,.65,0);
        assertTrue(PreviewBounds.scale(400,700,4,.65,2.6)<normal);
        assertTrue(PreviewBounds.scale(400,700,9,.65,0)<normal);
    }
}
