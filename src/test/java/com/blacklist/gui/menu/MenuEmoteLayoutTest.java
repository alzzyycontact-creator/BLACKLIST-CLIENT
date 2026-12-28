package com.blacklist.gui.menu;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MenuEmoteLayoutTest {
    @Test void retainsHomeFloorAcrossRepeatedFits() {
        var fit = MenuEmoteLayout.fit(1200,800,600,900,150,680,180,.85,0);
        assertEquals(680,fit.bottom());
        for(int i=0;i<20;i++) {
            var again=MenuEmoteLayout.fit(1200,800,600,fit.centerX(),fit.top(),fit.bottom(),fit.scale(),.85,0);
            assertEquals(fit,again);
        }
        float floor=Math.round(fit.bottom()-.101f*fit.scale());
        var toy=new MenuPlayerPresentation.Toy(fit.centerX(),floor-1.15*fit.scale(),0,0,null,0,0,0,0,0);
        var picture=MenuPlayerPresentation.Picture.of(toy,fit.scale(),1.45);
        // Static and throwable rendering use the same model offset at the home floor.
        double carriedBottom=picture.top()+picture.side()+picture.shiftY()*fit.scale();
        assertEquals(fit.bottom(),carriedBottom,1.1);
    }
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
