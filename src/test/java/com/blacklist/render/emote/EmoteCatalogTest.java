package com.blacklist.render.emote;

import org.junit.jupiter.api.Test;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import javax.imageio.ImageIO;
import static org.junit.jupiter.api.Assertions.*;

class EmoteCatalogTest {
    @Test void newEmotesHaveReadableAnimationsAndRealIcons() throws Exception {
        for (String name : new String[]{"Vape Hit", "Yart Hit", "Ride"}) {
            EmoteCatalog.Entry entry = EmoteCatalog.find(name);
            assertNotNull(entry, name);
            try (InputStream animation = getClass().getResourceAsStream("/assets/blacklist-client/emotes/" + entry.file());
                 InputStream icon = getClass().getResourceAsStream("/assets/blacklist-client/textures/gui/emotes/" + entry.file().replace(".json", ".png"))) {
                assertNotNull(animation, name);
                assertNotNull(icon, name);
                EmoteAnimation parsed = EmoteAnimation.parse(new InputStreamReader(animation, StandardCharsets.UTF_8), entry.loop());
                assertTrue(parsed.endTick > 0, name);
                if (name.equals("Ride")) assertTrue(parsed.loop, "Ride should loop");
                BufferedImage image = ImageIO.read(icon);
                assertNotNull(image, name);
                assertEquals(192, image.getWidth());
                assertEquals(192, image.getHeight());
                assertTrue(image.getColorModel().hasAlpha(), name);
            }
        }
        assertTrue(EmoteCatalog.find("Vape Hit").handProp());
        assertTrue(EmoteCatalog.find("Yart Hit").handProp());
        assertEquals("motorcycle", EmoteCatalog.find("Ride").prop());
        try (InputStream mesh = getClass().getResourceAsStream("/assets/blacklist-client/models/emotes/motorcycle/mesh.bin");
             InputStream texture = getClass().getResourceAsStream("/assets/blacklist-client/models/emotes/motorcycle/albedo.png")) {
            PropMesh.Data data = PropMesh.load(mesh);
            assertEquals(2, data.parts().size());
            assertTrue(data.triangles() > 100);
            assertNotNull(ImageIO.read(texture));
        }
    }
}
