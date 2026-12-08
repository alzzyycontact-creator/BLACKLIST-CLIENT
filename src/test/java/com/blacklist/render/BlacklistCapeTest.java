package com.blacklist.render;

import com.blacklist.appearance.CapeCatalog;
import com.blacklist.appearance.CapeTextures;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import javax.imageio.ImageIO;

class BlacklistCapeTest {
    @Test void bundledCapeLoadsWithoutAClientOrNetwork() throws Exception {
        var cape = CapeCatalog.find("Blacklist");
        assertNotNull(cape);
        assertTrue(cape.bundled());
        assertNotNull(CapeTextures.ready(cape));
        try (var input = getClass().getResourceAsStream("/assets/blacklist-client/textures/capes/blacklist.png")) {
            assertNotNull(input);
            var image = ImageIO.read(input);
            assertEquals(256, image.getWidth());
            assertEquals(128, image.getHeight());
        }
    }
}
