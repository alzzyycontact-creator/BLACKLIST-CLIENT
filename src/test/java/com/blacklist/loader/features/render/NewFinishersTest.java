package com.blacklist.loader.features.render;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NewFinishersTest {
    @Test void arcStartsAndEndsAtTheObservedPositionsAndStaysFinite() {
        Vec3d a = new Vec3d(2, 5, -1), b = new Vec3d(10, 3, 7);
        assertEquals(a, NewFinishers.arc(a, b, 0));
        assertTrue(NewFinishers.arc(a, b, 1).squaredDistanceTo(b) < 1e-12);
        Vec3d middle = NewFinishers.arc(a, b, .5);
        assertTrue(middle.y > (a.y + b.y) / 2);
        for (int i = 0; i < 2; i++) {
            var style = i == 0 ? w3.j.SOUL_ARC : w3.j.PORTAL_HAND;
            var effect = new w3(style, a, 0, 0, 1);
            for (int tick = 0; tick < 45; tick++) for (int part = 0; part < 6; part++) {
                Vec3d point = effect.Y(part, tick / 10.0, 0, h.W).W();
                assertTrue(Double.isFinite(point.x) && Double.isFinite(point.y) && Double.isFinite(point.z));
            }
        }
    }
}
