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
    /**
     * One fixed colour per light band so a scan reads at a glance: a single torch and
     * a double-lamp room never share a tint. The colours are deliberately not settings;
     * they were noise in the panel and the ramp below is the one that was asked for.
     */
    private static final int[] PALETTE = {
            -10181397, // 1-2
            -10040065, // 3-4
            -35287,    // 5-6
            -16711681, // 7-8
            -32641,    // 9-10
            -7811969,  // 11-12
            -65485,    // 13-14
            -65536     // 15
    };
    private final LightSurvey c = k ? null : new com.blacklist.loader.features.render.gd();
    private final View W = new View();

    public LightDebug() {
        super("Light Debug", "Shows underground spots where block light is brighter than skylight", Category.RENDER, -1);
        this.z.onChange(d -> this.a());
        this.C.onChange(d -> this.a());
        // The renderer keeps the palette as a static ramp, so it is pushed once and
        // never changes: there is nothing left to react to.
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
        return List.of(this.L, this.v);
    }

    private void pushPalette() {
        com.blacklist.loader.features.render.bz.palette(PALETTE.clone());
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

