package com.blacklist.gui.menu;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PreviewLookTest {
    @Test void nativeCameraYawFacesThePointerOnBothSidesDespiteAngledBody() {
        float body=-22;
        double left = Math.toRadians(body) - PreviewLook.yaw(-500, body);
        double right = Math.toRadians(body) - PreviewLook.yaw(500, body);
        assertTrue(left < 0); assertTrue(right > 0);
        assertEquals(0, Math.toRadians(body) - PreviewLook.yaw(0, body), .0001);
    }
    @Test void belowTheHeadLooksDownAndAboveLooksUp() {
        assertTrue(PreviewLook.pitch(200) > 0); assertTrue(PreviewLook.pitch(-200) < 0);
        assertEquals(0,PreviewLook.pitch(0));
    }
}
