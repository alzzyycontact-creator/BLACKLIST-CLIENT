/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.PassageScanFactory
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.client.world.ClientWorld
 */
package com.blacklist.module.modules.finding;

import com.blacklist.protection.SignedBody;
import com.blacklist.loader.PassageScan;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.world.ClientWorld;

public final class HolesESP
extends Module {
    private static final boolean W = HolesESP.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<PassageScan> s;
    private static Supplier<PassageScan> O;
    private final NumberSetting k = this.addSetting(new NumberSetting("Opacity", "Fill alpha of passage boxes, from 0 to 255", 60.0, 0.0, 255.0, 1.0));
    private final ColorSetting Q = this.addSetting(new ColorSetting("1x1 Color", "One-block-wide enclosed passages", -6283024));
    private final ColorSetting H = this.addSetting(new ColorSetting("3x1 Color", "Three-block-wide enclosed passages", -12058494));
    private final NumberSetting m = this.addSetting(new NumberSetting("Marker Limit", "Nearest boxes submitted in dense terrain", 4096.0, 256.0, 16384.0, 256.0));
    private final PassageScan S = W ? null : new com.blacklist.loader.features.render.bk();
    private final View A = new View();
    private static HolesESP U;

    public HolesESP() {
        super("Holes ESP", "Finds closed off vertical shafts in loaded terrain", Category.RENDER, -1);
        U = this;
        this.m.onChange(d -> {
            PassageScan passageScan = this.P();
            if (passageScan != null) {
                passageScan.markersChanged(this.A);
            }
        });
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(worldRenderContext -> this.F());
        ClientChunkEvents.CHUNK_LOAD.register((clientWorld, worldChunk) -> {
            if (!this.isRuntimeActive()) {
                return;
            }
            PassageScan passageScan = this.P();
            if (passageScan != null) {
                passageScan.chunkLoaded(clientWorld, worldChunk);
            }
        });
        ClientChunkEvents.CHUNK_UNLOAD.register((clientWorld, worldChunk) -> {
            PassageScan passageScan = this.P();
            if (passageScan != null) {
                passageScan.chunkUnloaded(this.A, clientWorld, worldChunk, this.isInGame());
            }
        });
    }

    public List<Setting<?>> appearanceSettings() {
        return List.of(this.k, this.Q, this.H);
    }

    public List<Setting<?>> limitSettings() {
        return List.of(this.m);
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.RENDER_ONLY);
    }

    @Override
    public void onEnable() {
        PassageScan passageScan = this.P();
        if (passageScan != null) {
            passageScan.start(HolesESP.getMc().world);
        }
        BlacklistLog.info("BaseFinding", "Holes ESP active: four-level collision passages, {} reads/tick", 8192);
    }

    @Override
    public void onDisable() {
        PassageScan passageScan = this.P();
        if (passageScan != null) {
            passageScan.stop();
        }
        BlacklistLog.debug("BaseFinding", "Holes ESP released scan and marker state", new Object[0]);
    }

    public static void observeBlockUpdate(ClientWorld clientWorld, BlockPos blockPos) {
        HolesESP holesESP = U;
        if (holesESP == null || !holesESP.isRuntimeActive() || !HolesESP.getMc().isOnThread()) {
            return;
        }
        PassageScan passageScan = holesESP.P();
        if (passageScan != null) {
            passageScan.blockUpdate(clientWorld, blockPos);
        }
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            return;
        }
        PassageScan passageScan = this.I();
        if (passageScan != null) {
            passageScan.tick(this.A);
        }
    }

    @SignedBody
    private void F() {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return;
        }
        PassageScan passageScan = this.I();
        if (passageScan != null) {
            passageScan.draw(this.A);
        }
    }

    @Override
    public String getStatus() {
        PassageScan passageScan = this.P();
        return (passageScan == null ? 0 : passageScan.passages()) + " passages";
    }

    private PassageScan I() {
        return W ? (s == null ? null : s.get()) : this.S;
    }

    private PassageScan P() {
        return W ? (O == null ? null : O.get()) : this.S;
    }

    public static void useStreamedScan(Supplier<PassageScan> supplier, Supplier<PassageScan> supplier2) {
        if (!W) {
            throw new IllegalStateException("The streamed Holes ESP host requires its bootstrap marker");
        }
        s = Objects.requireNonNull(supplier);
        O = Objects.requireNonNull(supplier2);
    }

    private final class View
    implements PassageScan.Host {
        private View() {
        }

        @Override
        public int opacity() {
            return ((Double)HolesESP.this.k.getValue()).intValue();
        }

        @Override
        public int singleColor() {
            return (Integer)HolesESP.this.Q.getValue();
        }

        @Override
        public int wideColor() {
            return (Integer)HolesESP.this.H.getValue();
        }

        @Override
        public long markerLimit() {
            return ((Double)HolesESP.this.m.getValue()).longValue();
        }
    }
}

