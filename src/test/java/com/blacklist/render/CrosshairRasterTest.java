package com.blacklist.render;

import com.blacklist.loader.features.render.wy;
import com.blacklist.module.modules.render.CustomCrosshair;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CrosshairRasterTest {
    @Test void eachPresetRasterizesVisiblePixels() {
        for (String shape : CustomCrosshair.SHAPES) {
            wy.l image = new wy(new wy.x(shape, 8, 2, false, 2.0)).l();
            assertTrue(java.util.Arrays.stream(image.j()).anyMatch(pixel -> (pixel >>> 24) != 0),
                    "No opaque pixels in " + shape);
        }
    }
}
