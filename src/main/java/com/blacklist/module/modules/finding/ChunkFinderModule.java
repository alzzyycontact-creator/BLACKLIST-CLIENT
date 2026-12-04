/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 */
package com.blacklist.module.modules.finding;

import com.blacklist.loader.ChunkSurvey;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.EspStyle;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.RenderServices;
import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;

public abstract class ChunkFinderModule
extends Module {
    private final NumberSetting B = this.addSetting(new NumberSetting("Scan Radius", "Loaded chunks around the player", 4.0, 1.0, 12.0, 1.0));
    private final NumberSetting W = this.addSetting(new NumberSetting("Sections Per Tick", "At most 4096 block reads per matching section", 2.0, 1.0, 8.0, 1.0));
    private final NumberSetting s = this.addSetting(new NumberSetting("Rescan Seconds", "Minimum interval between complete scans of a chunk", 2.0, 1.0, 30.0, 1.0));
    private final NumberSetting u = this.addSetting(new NumberSetting("Marker Y", "Height of the thin chunk markers", 64.0, -64.0, 320.0, 1.0));
    private final NumberSetting d = this.addSetting(new NumberSetting("Max Markers", "Nearest qualifying chunks drawn", 64.0, 1.0, 256.0, 1.0));
    private final ModeSetting n = this.addSetting(new ModeSetting("Marker Style", "Chunk outline or translucent slab", "Filled", "Box", "Corners", "Filled"));
    private final BooleanSetting i = this.addSetting(new BooleanSetting("Labels", "Evidence labels on the nearest 24 chunk markers", true));
    private final BooleanSetting N = this.addSetting(new BooleanSetting("Tracers", "Lines from the camera to chunk markers", false));
    private final BooleanSetting v = this.addSetting(new BooleanSetting("Notifications", "Deduplicated discoveries, at most one alert per second", true));
    private final BooleanSetting o = this.addSetting(new BooleanSetting("Chat Alerts", "Include coordinates and observed evidence in local chat", true));
    private final BooleanSetting k = this.addSetting(new BooleanSetting("Alert Sound", "Play a local chime for each delivered discovery alert", false));
    private final EspStyle H;

    protected ChunkFinderModule(String string, String string2) {
        super(string, string2, Category.RENDER, -1);
        ChunkFinderModule chunkFinderModule = this;
        this.H = new EspStyle(setting -> chunkFinderModule.addSetting(setting));
        this.H.visibility(() -> true, () -> true, () -> true, () -> this.n.is("Filled"));
        this.B.onChange(d -> this.resetScan("radius changed"));
        this.s.onChange(d -> this.resetScan("rescan interval changed"));
        this.v.onChange(bl -> {
            ChunkSurvey chunkSurvey = this.attachedSurvey();
            if (chunkSurvey != null) {
                chunkSurvey.alertsChanged();
            }
        });
        this.o.visibleWhen(this.v::getValue);
        this.k.visibleWhen(this.v::getValue);
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(worldRenderContext -> this.K());
        ClientChunkEvents.CHUNK_UNLOAD.register((clientWorld, worldChunk) -> {
            ChunkSurvey chunkSurvey = this.attachedSurvey();
            if (chunkSurvey != null) {
                chunkSurvey.unload(this.view(), clientWorld, worldChunk);
            }
        });
    }

    protected abstract ChunkSurvey survey();

    protected abstract ChunkSurvey attachedSurvey();

    protected abstract ChunkSurvey.Host view();

    public List<Setting<?>> detectionSettings() {
        return List.of();
    }

    public List<Setting<?>> scanSettings() {
        return List.of(this.B, this.W, this.s);
    }

    public List<Setting<?>> markerSettings() {
        return List.of(this.u, this.d, this.n, this.i, this.N);
    }

    public List<Setting<?>> alertSettings() {
        return List.of(this.v, this.o, this.k);
    }

    protected final void resetScan(String string) {
        ChunkSurvey chunkSurvey = this.attachedSurvey();
        if (chunkSurvey != null) {
            chunkSurvey.reset(this.view(), string);
        } else {
            RenderServices.findingDismiss(this.getName());
        }
    }

    @Override
    public void onEnable() {
        ChunkSurvey chunkSurvey = this.attachedSurvey();
        if (chunkSurvey != null) {
            chunkSurvey.enable(this.view());
        } else {
            RenderServices.findingDismiss(this.getName());
        }
        BlacklistLog.info("BaseFinding", "{} active: received-data scan, radius {}", this.getName(), ((Double)this.B.getValue()).intValue());
    }

    @Override
    public void onDisable() {
        ChunkSurvey chunkSurvey = this.attachedSurvey();
        if (chunkSurvey != null) {
            chunkSurvey.disable(this.view());
        } else {
            RenderServices.findingDismiss(this.getName());
        }
        BlacklistLog.debug("BaseFinding", "{} released world scan state", this.getName());
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            return;
        }
        ChunkSurvey chunkSurvey = this.survey();
        if (chunkSurvey != null) {
            chunkSurvey.tick(this.view());
        }
    }

    private void K() {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return;
        }
        ChunkSurvey chunkSurvey = this.survey();
        if (chunkSurvey != null) {
            chunkSurvey.draw(this.view());
        }
    }

    @Override
    public String getStatus() {
        ChunkSurvey chunkSurvey = this.attachedSurvey();
        return (chunkSurvey == null ? 0 : chunkSurvey.size()) + " chunks";
    }

    protected abstract class SharedView
    implements ChunkSurvey.Host {
        protected SharedView() {
        }

        @Override
        public String name() {
            return ChunkFinderModule.this.getName();
        }

        @Override
        public boolean runtimeActive() {
            return ChunkFinderModule.this.isRuntimeActive();
        }

        @Override
        public boolean inGame() {
            return ChunkFinderModule.this.isInGame();
        }

        @Override
        public double radius() {
            return (Double)ChunkFinderModule.this.B.getValue();
        }

        @Override
        public int sectionsPerTick() {
            return ((Double)ChunkFinderModule.this.W.getValue()).intValue();
        }

        @Override
        public long rescanSeconds() {
            return ((Double)ChunkFinderModule.this.s.getValue()).longValue();
        }

        @Override
        public double markerY() {
            return (Double)ChunkFinderModule.this.u.getValue();
        }

        @Override
        public int markerLimit() {
            return ((Double)ChunkFinderModule.this.d.getValue()).intValue();
        }

        @Override
        public String markerStyle() {
            return (String)ChunkFinderModule.this.n.getValue();
        }

        @Override
        public boolean labels() {
            return (Boolean)ChunkFinderModule.this.i.getValue();
        }

        @Override
        public boolean tracers() {
            return (Boolean)ChunkFinderModule.this.N.getValue();
        }

        @Override
        public boolean notifications() {
            return (Boolean)ChunkFinderModule.this.v.getValue();
        }

        @Override
        public boolean chatAlerts() {
            return (Boolean)ChunkFinderModule.this.o.getValue();
        }

        @Override
        public boolean alertSound() {
            return (Boolean)ChunkFinderModule.this.k.getValue();
        }

        @Override
        public EspStyle style() {
            return ChunkFinderModule.this.H;
        }

        @Override
        public void alert(String string) {
            RenderServices.findingNotify(ChunkFinderModule.this.getName(), string);
        }

        @Override
        public void dismissAlerts() {
            RenderServices.findingDismiss(ChunkFinderModule.this.getName());
        }
    }
}

