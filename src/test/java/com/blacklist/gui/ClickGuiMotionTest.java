package com.blacklist.gui;
import com.blacklist.config.MenuPreferences;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ClickGuiMotionTest {
    @Test void allEclipseOpeningEffectsFinishAtTheirActualWindowBounds() {
        for(String mode:MenuPreferences.ECLIPSE_OPEN_ANIMATIONS) {
            var matrix=ClickGuiMotion.transform(mode,1,450,320);
            assertEquals(1,matrix.m00(),.00001,mode);assertEquals(1,matrix.m11(),.00001,mode);
            assertEquals(0,matrix.m20(),.0001,mode);assertEquals(0,matrix.m21(),.0001,mode);
            assertEquals(1,ClickGuiMotion.opacity(mode,1),.00001,mode);
        }
    }
}
