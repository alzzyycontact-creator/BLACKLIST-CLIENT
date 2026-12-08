package com.blacklist.gui.menu;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MenuEmoteLayoutTest {
    @Test void vehicleFitsBesideNavigationWithoutOverflow() {
        var car = MenuEmoteLayout.fit(784, 362, 550, 690, 80, 300, 100, 2.65, 0);
        assertTrue(car.left() >= 558);
        assertTrue(car.right() <= 776);
        assertTrue(car.top() >= 0);
        assertTrue(car.bottom() <= 324);
        assertTrue(car.scale() < 100);
        assertTrue(car.right() - car.left() >= 2 * 2.65 * car.scale());
    }
    @Test void veryNarrowAreaDoesNotProduceNegativeBounds() {
        var fit = MenuEmoteLayout.fit(320, 200, 310, 300, 40, 160, 60, 2.65, 0);
        assertTrue(fit.right() > fit.left());
        assertTrue(fit.bottom() > fit.top());
        assertTrue(fit.scale() > 0);
    }
}
