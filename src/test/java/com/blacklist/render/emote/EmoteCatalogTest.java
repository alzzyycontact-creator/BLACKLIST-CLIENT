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
        for (String name : new String[]{"Vape Hit", "Yart Hit"}) {
            EmoteCatalog.Entry entry = EmoteCatalog.find(name);
            assertNotNull(entry, name);
            // Resolve the icon through the catalogue itself so the .json.gz naming rule
            // lives in exactly one place; the raw replace() was the magenta-square bug.
            String iconPath = "/assets/" + entry.icon().getNamespace() + "/" + entry.icon().getPath();
            try (InputStream animation = getClass().getResourceAsStream("/assets/blacklist/emotes/" + entry.file());
                 InputStream icon = getClass().getResourceAsStream(iconPath)) {
                assertNotNull(animation, name);
                assertNotNull(icon, name);
                EmoteAnimation parsed = EmoteAnimation.parse(new InputStreamReader(animation, StandardCharsets.UTF_8), entry.loop());
                assertTrue(parsed.endTick > 0, name);
                BufferedImage image = ImageIO.read(icon);
                assertNotNull(image, name);
                assertEquals(192, image.getWidth());
                assertEquals(192, image.getHeight());
                assertTrue(image.getColorModel().hasAlpha(), name);
            }
        }
        assertTrue(EmoteCatalog.find("Vape Hit").handProp());
        assertTrue(EmoteCatalog.find("Yart Hit").handProp());
        assertNull(EmoteCatalog.find("Ride"));
    }
}
