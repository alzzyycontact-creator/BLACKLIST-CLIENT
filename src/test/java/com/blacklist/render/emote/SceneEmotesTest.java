package com.blacklist.render.emote;

import com.blacklist.gui.menu.MenuEmoteCatalog;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SceneEmotesTest {
    @Test void missingMenuEmoteDoesNotCrashSceneLookup() {
        assertFalse(SceneProps.isScene(null));
        assertFalse(SceneProps.isScene(""));
        assertFalse(SceneProps.isScene("maybach"));
        assertTrue(SceneProps.isScene("cloud_sleep"));
        assertThrows(IllegalArgumentException.class, () -> SceneProps.build(null));
    }

    @Test void allScenesLoadAndReturnToNeutralAtTheLoopSeam() throws Exception {
        assertEquals(10, MenuEmoteCatalog.ENTRIES.size());
        assertEquals(SceneProps.NAMES, MenuEmoteCatalog.ENTRIES.stream().map(EmoteCatalog.Entry::prop).collect(java.util.stream.Collectors.toSet()));
        for (var entry : MenuEmoteCatalog.ENTRIES) {
            var animation = EmoteCatalog.load(entry);
            assertNotNull(animation, entry.label());
            assertTrue(animation.loop);
            assertTrue(animation.ignored().isEmpty(), entry.label() + " " + animation.ignored());
            float[] start = new float[EmoteAnimation.VALUES], end = new float[EmoteAnimation.VALUES], middle = new float[EmoteAnimation.VALUES];
            animation.sample(0, 0, start); animation.sample(119, 0, end); animation.sample(42, 0, middle);
            for (int i = 0; i < start.length; i++) if (!Float.isNaN(start[i])) assertEquals(start[i], end[i], 0.0001, entry.label() + " track " + i);
            int prop = EmoteAnimation.Part.PROP.ordinal() * 10 + 7;
            assertEquals(0, start[prop], .001, entry.label());
            assertTrue(middle[prop] >= .8 && middle[prop] <= 1.01, entry.label());
            try (var in = getClass().getResourceAsStream("/assets/blacklist-client/textures/gui/emotes/" + entry.prop() + ".png")) {
                assertNotNull(in, entry.label());
                var image = javax.imageio.ImageIO.read(in);
                assertNotNull(image, entry.label());
                assertEquals(192, image.getWidth());
                assertEquals(192, image.getHeight());
                assertTrue(image.getRGB(0, 0, 192, 192, null, 0, 192).length == 192 * 192);
                assertTrue(java.util.Arrays.stream(image.getRGB(0, 0, 192, 192, null, 0, 192)).distinct().limit(32).count() >= 32, entry.label() + " thumbnail blank");
            }
            var data = SceneProps.build(entry.prop());
            assertTrue(data.triangles() > 0 && data.triangles() < 16384, entry.label());
            assertEquals(2, data.parts().size());
        }
        for (String name : Set.of("Hover", "BL Wings", "Floating Crown")) {
            assertTrue(MenuEmoteCatalog.ENTRIES.contains(EmoteCatalog.find(name)), name);
        }
        assertFalse(MenuEmoteCatalog.ENTRIES.contains(EmoteCatalog.find("Maybach Bounce")));
    }
}
