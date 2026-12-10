/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.LightSurveyFactory
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 */
package com.blacklist.module.modules.finding;

import com.blacklist.loader.LightSurvey;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;

public final class LightDebug
extends Module {
    private static final boolean k = LightDebug.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<LightSurvey> F;
    private static Supplier<LightSurvey> n;
    private final NumberSetting z = this.addSetting(new NumberSetting("Max Y", "Highest layer to inspect, starting at Y -64", -50.0, -64.0, 16.0, 1.0));
    private final NumberSetting C = this.addSetting(new NumberSetting("Chunk Radius", "Loaded square radius around your current chunk", 8.0, 1.0, 12.0, 1.0));
    private final NumberSetting L = this.addSetting(new NumberSetting("Alpha", "Opacity of light-strength colored block volumes", 160.0, 0.0, 255.0, 1.0));
    private final NumberSetting v = this.addSetting(new NumberSetting("Render Limit", "Nearest chunk light runs drawn per frame; all scan data is retained", 16384.0, 1024.0, 65536.0, 1024.0));
    // One colour per light band, so a scan reads at a glance: a single torch and a
    // double-lamp room no longer share a tint. The owner asked for eight manual
    // colours instead of the automatic ramp.
    private final ColorSetting c1 = this.addSetting(new ColorSetting("Light 1-2", "Colour for block light levels 1 and 2", -10181397));
    private final ColorSetting c2 = this.addSetting(new ColorSetting("Light 3-4", "Colour for block light levels 3 and 4", -10040065));
    private final ColorSetting c3 = this.addSetting(new ColorSetting("Light 5-6", "Colour for block light levels 5 and 6", -35287));
    private final ColorSetting c4 = this.addSetting(new ColorSetting("Light 7-8", "Colour for block light levels 7 and 8", -16711681));
    private final ColorSetting c5 = this.addSetting(new ColorSetting("Light 9-10", "Colour for block light levels 9 and 10", -32641));
    private final ColorSetting c6 = this.addSetting(new ColorSetting("Light 11-12", "Colour for block light levels 11 and 12", -7811969));
    private final ColorSetting c7 = this.addSetting(new ColorSetting("Light 13-14", "Colour for block light levels 13 and 14", -65485));
    private final ColorSetting c8 = this.addSetting(new ColorSetting("Light 15", "Colour for full block light, level 15", -65536));
    private final LightSurvey c = k ? null : new com.blacklist.loader.features.render.gd();
    private final View W = new View();

    public LightDebug() {
        super("Light Debug", "Shows underground spots where block light is brighter than skylight", Category.RENDER, -1);
        this.z.onChange(d -> this.a());
        this.C.onChange(d -> this.a());
        // The renderer keeps the palette as a static ramp, so the eight colours are
        // pushed into it whenever one changes rather than read per vertex.
        for (Setting<?> setting : List.of(this.c1, this.c2, this.c3, this.c4, this.c5, this.c6, this.c7, this.c8)) {
            setting.onChange(ignored -> this.pushPalette());
        }
        this.pushPalette();
        // END_MAIN only fires while the F3 debug overlay is up, which is
        // why Light Debug looked broken to anyone who did not have it open. END_MAIN
        // runs every frame with the world already submitted.
        WorldRenderEvents.END_MAIN.register(worldRenderContext -> this.S());
        ClientChunkEvents.CHUNK_UNLOAD.register((clientWorld, worldChunk) -> {
            LightSurvey lightSurvey = this.s();
            if (lightSurvey != null) {
                lightSurvey.unload(clientWorld, worldChunk);
            }
        });
    }

    public List<Setting<?>> scanSettings() {
        return List.of(this.z, this.C);
    }

    public List<Setting<?>> visualSettings() {
        return List.of(this.L, this.v, this.c1, this.c2, this.c3, this.c4, this.c5, this.c6, this.c7, this.c8);
    }

    private void pushPalette() {
        com.blacklist.loader.features.render.bz.palette(new int[]{
                (Integer) this.c1.getValue(),
                (Integer) this.c2.getValue(),
                (Integer) this.c3.getValue(),
                (Integer) this.c4.getValue(),
                (Integer) this.c5.getValue(),
                (Integer) this.c6.getValue(),
                (Integer) this.c7.getValue(),
                (Integer) this.c8.getValue()
        });
    }

    private void a() {
        LightSurvey lightSurvey = this.s();
        if (lightSurvey != null) {
            lightSurvey.reset();
        }
    }

    @Override
    public void onEnable() {
        LightSurvey lightSurvey = this.s();
        if (lightSurvey != null) {
            lightSurvey.start(LightDebug.getMc().world);
        }
        BlacklistLog.info("BaseFinding", "Light Debug active: block light above sky, Y -64..{}, radius {}", this.z.getValue(), this.C.getValue());
    }

    @Override
    public void onDisable() {
        LightSurvey lightSurvey = this.s();
        BlacklistLog.debug("BaseFinding", "Light Debug cleanup: {} lit chunks", lightSurvey == null ? 0 : lightSurvey.trackedChunks());
        if (lightSurvey != null) {
            lightSurvey.stop();
        }
        com.blacklist.loader.features.render.bz.palette(null);
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            return;
        }
        LightSurvey lightSurvey = this.W();
        if (lightSurvey != null) {
            lightSurvey.tick(this.W);
        }
    }

    private void S() {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return;
        }
        LightSurvey lightSurvey = this.W();
        if (lightSurvey != null) {
            lightSurvey.draw(this.W);
        }
    }

    @Override
    public String getStatus() {
        LightSurvey lightSurvey = this.s();
        return (lightSurvey == null ? 0 : lightSurvey.litChunks()) + " lit chunks";
    }

    private LightSurvey W() {
        return k ? (F == null ? null : F.get()) : this.c;
    }

    private LightSurvey s() {
        return k ? (n == null ? null : n.get()) : this.c;
    }

    public static void useStreamedSurvey(Supplier<LightSurvey> supplier, Supplier<LightSurvey> supplier2) {
        if (!k) {
            throw new IllegalStateException("The streamed Light Debug host requires its bootstrap marker");
        }
        F = Objects.requireNonNull(supplier);
        n = Objects.requireNonNull(supplier2);
    }

    private final class View
    implements LightSurvey.Host {
        private View() {
        }

        @Override
        public int maximumY() {
            return ((Double)LightDebug.this.z.getValue()).intValue();
        }

        @Override
        public int radius() {
            return ((Double)LightDebug.this.C.getValue()).intValue();
        }

        @Override
        public double alpha() {
            return (Double)LightDebug.this.L.getValue();
        }

        @Override
        public int renderLimit() {
            return ((Double)LightDebug.this.v.getValue()).intValue();
        }
    }
}

