package com.blacklist.loader.features.render;

import org.junit.jupiter.api.Test;
import javax.imageio.ImageIO;
import static org.junit.jupiter.api.Assertions.*;

class EmeraldKnifeTest {
    @Test void gemstoneImageAndProjectedBladeUvsAreUsableForEveryKnife() throws Exception {
        var image = ImageIO.read(getClass().getResourceAsStream("/assets/blacklist-client/knives/emerald.png"));
        assertEquals(256, image.getWidth());
        assertEquals(256, image.getHeight());
        for (String name : new String[] {"butterfly", "karambit", "bayonet", "stiletto", "m9"}) {
            var mesh = i.G(getClass().getResourceAsStream("/assets/blacklist-client/knives/" + name + ".bin"));
            var blade = mesh.Z().stream().filter(i.l::r).findFirst().orElseThrow();
            float[] uv = rc.emeraldUv(blade);
            assertEquals(blade.T().length / 4, uv.length, name);
            float minU = 1, maxU = 0, minV = 1, maxV = 0;
            for (int n = 0; n < uv.length; n += 2) {
                assertTrue(Float.isFinite(uv[n]) && uv[n] >= 0 && uv[n] <= 1, name);
                assertTrue(Float.isFinite(uv[n + 1]) && uv[n + 1] >= 0 && uv[n + 1] <= 1, name);
                minU = Math.min(minU, uv[n]); maxU = Math.max(maxU, uv[n]);
                minV = Math.min(minV, uv[n + 1]); maxV = Math.max(maxV, uv[n + 1]);
            }
            assertTrue(maxU - minU > .9f && maxV - minV > .9f, name);
        }
    }
}
