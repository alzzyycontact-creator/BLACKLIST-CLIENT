package com.blacklist.render;

import com.blacklist.config.ModuleProfileState;
import com.blacklist.loader.ImpactBursts;
import com.blacklist.loader.features.render.ImpactBurstsRuntime;
import com.blacklist.loader.features.render.gh;
import com.blacklist.loader.features.render.h;
import com.blacklist.loader.features.render.w3;
import com.blacklist.loader.features.render.we;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.modules.render.ChinaHat;
import com.google.gson.JsonObject;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.Test;
import javax.imageio.ImageIO;
import static org.junit.jupiter.api.Assertions.*;

class BrandEffectsTest {
    private static Module module(String name) {
        return new Module(name, "", Category.VISUALS, -1) {};
    }

    @Test void migratesOldPresetsWithoutLosingOtherSettings() {
        for (String module : new String[]{"JumpFX", "KillFX", "TargetAura"}) {
            String key = module.equals("JumpFX") ? "Mode" : "Style";
            for (String old : new String[]{"Hex Star", "Star of David"}) {
                JsonObject root = new JsonObject(), settings = new JsonObject();
                settings.addProperty(key, old); settings.addProperty("untouched", 42); root.add("settings", settings);
                JsonObject migrated = ModuleProfileState.migrate(module(module), root).getAsJsonObject("settings");
                assertEquals("BL", migrated.get(key).getAsString());
                assertEquals(42, migrated.get("untouched").getAsInt());
                assertEquals(old, settings.get(key).getAsString());
            }
        }
        JsonObject root = new JsonObject(), settings = new JsonObject();
        settings.addProperty("Preset", "Cash"); root.add("settings", settings);
        assertEquals("BL", ModuleProfileState.migrate(module("HitFX"), root).getAsJsonObject("settings").get("Preset").getAsString());
        JsonObject hat = new JsonObject(); hat.addProperty("Star Color", 12345); ChinaHat.migrate(hat);
        assertFalse(hat.has("BL Color"));
        assertFalse(hat.has("Star Color"));
        hat.addProperty("Kippah", true); hat.addProperty("Cap", true);
        hat.addProperty("Crown", true); ChinaHat.migrate(hat);
        assertFalse(hat.has("Kippah")); assertFalse(hat.has("Cap")); assertTrue(hat.get("Crown").getAsBoolean());
        assertTrue(new ChinaHat().getSettings().stream().noneMatch(s -> s.getName().startsWith("Cap") || s.getName().equals("BL Color")));
    }

    @Test void allLogoConsumersHaveValidGeometry() {
        assertEquals(4, BrandMark.PATHS.size());
        for (var path : BrandMark.PATHS) {
            assertTrue(path.size() >= 5);
            assertEquals(path.getFirst(), path.getLast(), "each letter/counter remains closed");
            for (var point : path) assertTrue(Math.abs(point.x()) <= 1 && Math.abs(point.y()) <= 1);
        }
        assertTrue(we.i.size() > 20);
        assertEquals(6, we.BODY.size());
        w3 kill = new w3(w3.j.l, Vec3d.ZERO, 0, 0, 1);
        for (int i = 0; i < 6; i++) {
            assertTrue(h.Q(kill, 2, h.W, i).N() > 0);
            assertNotNull(kill.Y(i, 2, 1, h.W).z());
        }
        assertTrue(gh.J(.3, .15, .02).stream().anyMatch(gh.h::w), "cap has embroidered geometry");
    }

    @Test void blImpactEmitsPaperParticles() {
        ParticleEngine particles = new ParticleEngine();
        var recipe = new ImpactBursts.Recipe("BL", "Glow", 18, .08, .8, 1000, 64, -1, -1,
                false, true, false, 1, 1, .1, false, 1, 15, .25, 1.5, .08, .015, 1, false);
        new ImpactBurstsRuntime().emitImpact(particles, Vec3d.ZERO, .6, 1.8, new Vec3d(0, 0, 1), recipe);
        assertEquals(14, particles.count());
    }

    @Test void brandedMoneyKeepsBothAtlasFacesAndUvLayout() throws Exception {
        try (var stream = getClass().getResourceAsStream("/assets/blacklist-client/textures/particles/cash.png")) {
            assertNotNull(stream);
            var image = ImageIO.read(stream);
            assertEquals(1056, image.getWidth()); assertEquals(256, image.getHeight());
            for (int face : new int[]{0, 528}) {
                int redInk = 0;
                for (int y = 170; y < 225; y++) for (int x = face + 45; x < face + 300; x++) {
                    int rgb = image.getRGB(x, y), r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
                    if (r > g * 1.3 && r > b * 1.2 && r > 35) redInk++;
                }
                assertTrue(redInk > 150, "handwritten ink on both faces");
            }
        }
    }
}
