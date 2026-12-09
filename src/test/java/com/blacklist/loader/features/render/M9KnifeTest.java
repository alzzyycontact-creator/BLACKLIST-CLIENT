package com.blacklist.loader.features.render;

import com.blacklist.loader.KnifeKind;
import org.junit.jupiter.api.Test;
import javax.imageio.ImageIO;
import java.util.Set;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;

class M9KnifeTest {
    @Test void assetHasDistinctTexturedBladeAndHandleAndAnimation() throws Exception {
        var image = ImageIO.read(getClass().getResourceAsStream("/assets/blacklist-client/knives/m9.png"));
        assertEquals(1024, image.getWidth());
        assertEquals(512, image.getHeight());
        var mesh = i.G(getClass().getResourceAsStream("/assets/blacklist-client/knives/m9.bin"));
        assertEquals(Set.of("blade", "body"), mesh.Z().stream().map(i.l::k).collect(Collectors.toSet()));
        assertEquals(KnifeKind.M9, KnifeKind.named("M9 Bayonet"));
        for (var part : mesh.Z()) {
            assertEquals(part.k().equals("blade"), part.r());
            var data = part.T();
            assertTrue(data.length > 1000);
            assertEquals(0, data.length % 32);
            for (int n = 0; n < data.length; n += 8) {
                assertTrue(data[n + 3] >= (part.r() ? 0 : .5f) && data[n + 3] <= (part.r() ? .5f : 1));
                assertTrue(data[n + 4] >= 0 && data[n + 4] <= 1);
            }
        }
        assertTrue(mesh.A().b().length > 1, "equip frames");
        assertTrue(mesh.A().L().length > 1, "inspect frames");
        assertTrue(mesh.A().E().length > 1, "attack frames");
        assertNotEquals(mesh.A().L()[0][3], mesh.A().L()[mesh.A().L().length / 2][3], "inspect changes pose");
    }

    @Test void m9CanEquipInspectAndInterruptForAttack() {
        var state = new j();
        var item = new Object();
        assertEquals(1, state.b(item, KnifeKind.M9, 0, 0, false).T);
        // Feed small time steps: large render gaps intentionally reset the animation.
        for (int n = 1; n <= 10; n++) state.b(item, KnifeKind.M9, n / 10.0, 0, false);
        assertTrue(state.s(1.0, 2.0));
        assertEquals(2, state.b(item, KnifeKind.M9, 1.1, 0, false).T);
        assertEquals(3, state.b(item, KnifeKind.M9, 1.2, .5f, false).T);
        assertEquals(0, state.b(item, KnifeKind.M9, 1.3, 0, false).T);
    }
}
