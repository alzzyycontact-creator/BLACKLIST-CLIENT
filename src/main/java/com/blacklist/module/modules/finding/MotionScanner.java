/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.MotionSurveyFactory
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.network.packet.s2c.play.LightData
 */
package com.blacklist.module.modules.finding;

import com.blacklist.loader.MotionSurvey;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.RenderServices;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.s2c.play.LightData;

public final class MotionScanner
extends Module {
    private static final boolean J = MotionScanner.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<MotionSurvey> z;
    private static Supplier<MotionSurvey> p;
    private final NumberSetting A = this.addSetting(new NumberSetting("Opacity", "Opacity of detected chunk volumes", 140.0, 10.0, 255.0, 1.0));
    private final NumberSetting u = this.addSetting(new NumberSetting("Sensitivity", "Minimum nearby anomalous chunks required for a discovery", 1.0, 1.0, 5.0, 1.0));
    private final BooleanSetting R = this.addSetting(new BooleanSetting("HUD Notification", "Show a local discovery notification", true));
    private final BooleanSetting Y = this.addSetting(new BooleanSetting("Sound Notification", "Play the source note-block chime on a discovery", true));
    private final BooleanSetting s = this.addSetting(new BooleanSetting("Chat Notifications", "Write discoveries to local chat", true));
    private final BooleanSetting B = this.addSetting(new BooleanSetting("Show Coords", "Include representative chunk-center coordinates in chat", true));
    private final BooleanSetting r = this.addSetting(new BooleanSetting("Show Tracers", "Draw camera-to-discovery lines", false));
    private final NumberSetting K = this.addSetting(new NumberSetting("Tracers Alpha", "Opacity of camera-to-discovery lines", 70.0, 0.0, 255.0, 1.0));
    private final ColorSetting b = this.addSetting(new ColorSetting("Highlight Color", "Detected chunk and tracer color; source blue by default", -14122241));
    private final MotionSurvey x = J ? null : new com.blacklist.loader.features.render.rs();
    private final View h = new View();
    private static MotionScanner P;
    private static final int S = 4096;
    private static final long g = 0x1000000L;
    private static final int W = 2048;
    private final ArrayDeque<PendingLight> k = new ArrayDeque();
    private final byte[][] M = new byte[256][];
    private ClientWorld d;
    private long L;
    private boolean D;

    public MotionScanner() {
        super("Motion Scanner", "Looks for weird skylight patterns below sea level", Category.RENDER, -1);
        P = this;
        this.K.visibleWhen(this.r::getValue);
        this.B.visibleWhen(this.s::getValue);
        this.u.onChange(d -> {
            MotionSurvey motionSurvey = this.p();
            if (motionSurvey != null) {
                motionSurvey.sensitivityChanged();
            }
        });
        ClientChunkEvents.CHUNK_UNLOAD.register((clientWorld, worldChunk) -> {
            MotionSurvey motionSurvey;
            if (clientWorld == this.d) {
                this.e(worldChunk.getPos().x, worldChunk.getPos().z);
            }
            if ((motionSurvey = this.p()) != null) {
                motionSurvey.unload(clientWorld, worldChunk);
            }
        });
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(worldRenderContext -> this.i());
    }

    public List<Setting<?>> detectionSettings() {
        return List.of(this.u);
    }

    public List<Setting<?>> alertSettings() {
        return List.of(this.R, this.Y, this.s, this.B);
    }

    public List<Setting<?>> visualSettings() {
        return List.of(this.A, this.b, this.r, this.K);
    }

    private void p(ClientWorld clientWorld) {
        this.c();
        MotionSurvey motionSurvey = this.p();
        if (motionSurvey != null) {
            motionSurvey.reset(this.h, clientWorld);
        } else {
            RenderServices.findingDismiss(this.getName());
        }
    }

    @Override
    public void onEnable() {
        this.p(MotionScanner.getMc().world);
        BlacklistLog.info("BaseFinding", "Motion Scanner active: explicit zeroed sky-light sections below Y 62, cluster threshold {}", this.u.getValue());
    }

    @Override
    public void onDisable() {
        this.c();
        MotionSurvey motionSurvey = this.p();
        BlacklistLog.debug("BaseFinding", "Motion Scanner cleanup: {} tracked chunks", motionSurvey == null ? 0 : motionSurvey.tracked());
        this.p(null);
    }

    public static void capture(ClientWorld clientWorld, int n, int n2, LightData lightData) {
        MotionScanner motionScanner = P;
        if (motionScanner == null || !motionScanner.isRuntimeActive() || clientWorld == null || lightData == null) {
            return;
        }
        MinecraftClient minecraftClient = MotionScanner.getMc();
        if (!minecraftClient.isOnThread() || minecraftClient.world != clientWorld || minecraftClient.player == null || minecraftClient.player.getY() < 0.0) {
            return;
        }
        MotionSurvey motionSurvey = motionScanner.N();
        if (motionSurvey == null) {
            motionScanner.e(clientWorld, n, n2, lightData);
            return;
        }
        motionScanner.a(motionSurvey);
        motionSurvey.capture(motionScanner.h, clientWorld, n, n2, lightData.getInitedSky(), lightData.getUninitedSky(), lightData.getSkyNibbles());
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            return;
        }
        MotionSurvey motionSurvey = this.N();
        if (motionSurvey == null) {
            return;
        }
        this.a(motionSurvey);
        motionSurvey.tick(this.h);
    }

    private void e(ClientWorld clientWorld, int n, int n2, LightData lightData) {
        if (clientWorld != this.d) {
            this.c();
            this.d = clientWorld;
        }
        if (clientWorld.getChunkManager().getWorldChunk(n, n2) == null) {
            return;
        }
        ArrayList<byte[]> arrayList = new ArrayList<byte[]>();
        for (byte[] byArray : lightData.getSkyNibbles()) {
            arrayList.add(byArray == null ? null : this.W(byArray));
        }
        PendingLight pendingLight = new PendingLight(n, n2, (BitSet)lightData.getInitedSky().clone(), (BitSet)lightData.getUninitedSky().clone(), Collections.unmodifiableList(arrayList));
        this.k.addLast(pendingLight);
        this.L += this.a(pendingLight);
        while (this.k.size() > 4096 || this.L > 0x1000000L) {
            this.L -= this.a(this.k.removeFirst());
            if (!this.D) {
                BlacklistLog.warn("BaseFinding", "Motion Scanner held {} light packets before the feature loaded; older chunks wait for a later light update", this.k.size());
            }
            this.D = true;
        }
    }

    private byte[] W(byte[] byArray) {
        if (byArray.length != 2048) {
            return (byte[])byArray.clone();
        }
        byte by = byArray[0];
        for (byte by2 : byArray) {
            if (by2 == by) continue;
            return (byte[])byArray.clone();
        }
        if (this.M[by & 0xFF] == null) {
            this.M[by & 0xFF] = (byte[])byArray.clone();
        }
        return this.M[by & 0xFF];
    }

    private long a(PendingLight pendingLight) {
        long l = 0L;
        for (byte[] byArray : pendingLight.skyArrays()) {
            if (byArray == null || byArray.length == 2048 && this.M[byArray[0] & 0xFF] == byArray) continue;
            l += (long)byArray.length;
        }
        return l;
    }

    private void a(MotionSurvey motionSurvey) {
        if (this.k.isEmpty()) {
            return;
        }
        ClientWorld clientWorld = this.d;
        int n = this.k.size();
        if (clientWorld == MotionScanner.getMc().world) {
            while (!this.k.isEmpty()) {
                PendingLight pendingLight = this.k.removeFirst();
                motionSurvey.capture(this.h, clientWorld, pendingLight.x(), pendingLight.z(), pendingLight.skyMask(), pendingLight.emptySkyMask(), pendingLight.skyArrays());
            }
        }
        BlacklistLog.debug("BaseFinding", "Motion Scanner handed {} light packets held before the feature loaded", n);
        this.c();
    }

    private void e(int n, int n2) {
        this.k.removeIf(pendingLight -> {
            boolean bl;
            boolean bl2 = bl = pendingLight.x() == n && pendingLight.z() == n2;
            if (bl) {
                this.L -= this.a((PendingLight)pendingLight);
            }
            return bl;
        });
    }

    private void c() {
        this.k.clear();
        this.L = 0L;
        this.d = null;
        this.D = false;
    }

    private void i() {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return;
        }
        MotionSurvey motionSurvey = this.N();
        if (motionSurvey != null) {
            motionSurvey.draw(this.h);
        }
    }

    @Override
    public String getStatus() {
        MotionSurvey motionSurvey = this.p();
        return (motionSurvey == null ? 0 : motionSurvey.discoveries()) + " discoveries";
    }

    private MotionSurvey N() {
        return J ? (z == null ? null : z.get()) : this.x;
    }

    private MotionSurvey p() {
        return J ? (p == null ? null : p.get()) : this.x;
    }

    public static void useStreamedSurvey(Supplier<MotionSurvey> supplier, Supplier<MotionSurvey> supplier2) {
        if (!J) {
            throw new IllegalStateException("The streamed Motion Scanner host requires its bootstrap marker");
        }
        z = Objects.requireNonNull(supplier);
        p = Objects.requireNonNull(supplier2);
    }

    private final class View
    implements MotionSurvey.Host {
        private View() {
        }

        @Override
        public int sensitivity() {
            return ((Double)MotionScanner.this.u.getValue()).intValue();
        }

        @Override
        public boolean hudNotification() {
            return (Boolean)MotionScanner.this.R.getValue();
        }

        @Override
        public boolean soundNotification() {
            return (Boolean)MotionScanner.this.Y.getValue();
        }

        @Override
        public boolean chatNotifications() {
            return (Boolean)MotionScanner.this.s.getValue();
        }

        @Override
        public boolean showCoords() {
            return (Boolean)MotionScanner.this.B.getValue();
        }

        @Override
        public boolean showTracers() {
            return (Boolean)MotionScanner.this.r.getValue();
        }

        @Override
        public double tracerAlpha() {
            return (Double)MotionScanner.this.K.getValue();
        }

        @Override
        public int highlightColor() {
            return (Integer)MotionScanner.this.b.getValue();
        }

        @Override
        public int opacity() {
            return ((Double)MotionScanner.this.A.getValue()).intValue();
        }

        @Override
        public void alert(String string) {
            RenderServices.findingNotify(MotionScanner.this.getName(), string);
        }

        @Override
        public void dismissAlerts() {
            RenderServices.findingDismiss(MotionScanner.this.getName());
        }
    }

    private record PendingLight(int x, int z, BitSet skyMask, BitSet emptySkyMask, List<byte[]> skyArrays) {
    }
}

