/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.automation.AutoTunnelFactory
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Vec3i
 *  net.minecraft.util.math.Vec2f
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.world;

import com.blacklist.control.InteractionController;
import com.blacklist.world.NativeMining;
import com.blacklist.world.TunnelMotion;
import com.blacklist.world.WorldAutomation;
import com.blacklist.loader.TunnelDig;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;

public final class AutoTunnel
extends WorldAutomation {
    private static AutoTunnel r;
    private final BooleanSetting n = this.flag("Legit", "Select the best hotbar tool while smoothly aiming at each block", false);
    private final ModeSetting G = this.addSetting(new ModeSetting("Width", "Tunnel cross section; 1x1 is a crawl tunnel that needs a crawling start", "1x2", "1x1", "1x2", "3x3"));
    private final NumberSetting o = this.number("Reach", "How far ahead to mine", 4.0, 2.0, 6.0, 1.0);
    private final BooleanSetting Y = this.flag("Base finder", "Walk a fixed heading, avoid hazards and stop at nearby storage clusters", false);
    private final NumberSetting O = this.number("Hazard scan", "Distance ahead to inspect lava, water and drops", 6.0, 3.0, 12.0, 1.0);
    private final BooleanSetting k = this.flag("Avoid lava", "Avoid lava beside, above and below the tunnel", true);
    private final BooleanSetting h = this.flag("Avoid water", "Avoid water that would flood the tunnel", true);
    private final BooleanSetting M = this.flag("Avoid drops", "Avoid drops of two or more blocks", true);
    private final BooleanSetting J = this.flag("Avoid gravel", "Avoid falling sand and gravel above the tunnel", false);
    private final NumberSetting p = this.number("Detour", "Maximum sideways distance for a safe return to the main heading", 4.0, 2.0, 12.0, 1.0);
    private final BooleanSetting s = this.l("Chests", "Include chests and trapped chests", true);
    private final BooleanSetting L = this.l("Barrels", "Include barrels", true);
    private final BooleanSetting z = this.l("Ender Chests", "Include ender chests", true);
    private final BooleanSetting d = this.l("Hoppers", "Include hoppers", true);
    private final BooleanSetting l = this.l("Spawners", "Include mob spawners", true);
    private final BooleanSetting x = this.l("Shulker Boxes", "Include uncolored and all colored shulker boxes", true);
    private final NumberSetting C = this.number("Blocks to flag", "Selected storage blocks within 12 blocks of each other needed for a find", 5.0, 1.0, 64.0, 1.0);
    private final BooleanSetting F = this.flag("Skip dungeons", "Ignore spawners on cobblestone floors or near cobwebs", true);
    private final NumberSetting t = this.number("Ignore near start", "Ignore finds this close to the starting point", 48.0, 0.0, 256.0, 8.0);
    private final ModeSetting W = this.addSetting(new ModeSetting(this, "On find", "Report and stop, or disconnect after reporting", "Notify and stop", new String[]{"Notify and stop", "Leave"}){

        @Override
        public String getModeLabel(String string) {
            return string.equals("Notify and stop") ? "Notify & stop" : string;
        }

        @Override
        public String getValueAsString() {
            return this.getModeLabel((String)this.getValue());
        }
    });
    private final BooleanSetting v = this.flag("Log finds", "Append time, server, dimension and coordinates to config/blacklist-client/bases.txt", true);
    private final NumberSetting w = this.number("Save tool at", "Stop before the selected tool has fewer remaining uses; zero allows breaking", 30.0, 0.0, 200.0, 5.0);
    private final NumberSetting A = this.number("Stop at health", "Stop when health reaches this value; zero disables the limit", 8.0, 0.0, 20.0, 1.0);
    private final TunnelDig.Settings H;
    private static final boolean m;
    private static Supplier<TunnelDig> i;
    private static Supplier<TunnelDig> D;
    private TunnelDig T;
    private TunnelDig b;

    private BooleanSetting l(final String string, String string2, boolean bl) {
        return this.addSetting(new BooleanSetting(this, "Storage " + string, string2, bl){

            @Override
            public String getDisplayName() {
                return "Storage: " + string;
            }
        });
    }

    public AutoTunnel() {
        super("Auto Tunnel", "Digs and walks a straight 1x1, 1x2 or 3x3 tunnel, even with a menu open");
        r = this;
        for (Setting setting : List.of(this.O, this.p, this.s, this.L, this.z, this.d, this.l, this.x, this.C, this.t, this.W, this.v)) {
            setting.visibleWhen(this.Y::getValue);
        }
        this.F.visibleWhen(() -> (Boolean)this.Y.getValue() != false && (Boolean)this.l.getValue() != false);
        this.Y.onChange(bl -> this.w());
        this.G.onChange(string -> this.w());
        for (BooleanSetting booleanSetting : List.of(this.s, this.L, this.z, this.d, this.l, this.x, this.F)) {
            booleanSetting.onChange(bl -> {
                TunnelDig tunnelDig = this.J();
                if (tunnelDig != null) {
                    tunnelDig.storageChanged();
                }
            });
        }
        this.H = new TunnelDig.Settings(this.n, this.G, this.o, this.Y, this.O, this.k, this.h, this.M, this.J, this.p, this.s, this.L, this.z, this.d, this.l, this.x, this.C, this.F, this.t, this.W, this.v, this.w, this.A);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.w();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.w();
    }

    @Override
    public boolean allowsScreenInteractions() {
        return true;
    }

    public static boolean keepsWorldRunning() {
        AutoTunnel autoTunnel = r;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return autoTunnel != null && autoTunnel.isRuntimeActive() && InteractionController.allowed(autoTunnel) && minecraftClient.getOverlay() == null && minecraftClient.player.networkHandler.isLoaded();
    }

    @Override
    protected void aimAt(Vec3d vec3d, float f) {
        TunnelDig tunnelDig = this.J();
        if (tunnelDig != null) {
            tunnelDig.aimAt(vec3d, f);
        }
    }

    private void w() {
        TunnelDig tunnelDig = this.J();
        if (tunnelDig != null) {
            tunnelDig.reset();
            return;
        }
        InteractionController.cancel(this);
        NativeMining.release(this);
    }

    @Override
    public void onTick() {
        TunnelDig tunnelDig = this.n();
        if (tunnelDig == null) {
            NativeMining.release(this);
            this.status("Waiting for the feature to load");
            return;
        }
        tunnelDig.tick();
    }

    private TunnelDig n() {
        TunnelDig tunnelDig;
        if (m) {
            tunnelDig = i == null ? null : i.get();
        } else {
            if (this.T == null) {
                this.T = null;
            }
            tunnelDig = this.T;
        }
        if (tunnelDig != null && tunnelDig != this.b) {
            this.b = tunnelDig;
            tunnelDig.attach(this, this.H);
            if (m) {
                BlacklistLog.info(this.getName(), "Delivered dig attached; the tunnel starts from where you stand", new Object[0]);
            }
        }
        return tunnelDig;
    }

    private TunnelDig J() {
        TunnelDig tunnelDig = m ? (D == null ? null : D.get()) : this.T;
        return tunnelDig != null && tunnelDig == this.b ? tunnelDig : null;
    }

    public static void useStreamedDig(Supplier<TunnelDig> supplier, Supplier<TunnelDig> supplier2) {
        if (!m) {
            throw new IllegalStateException("The streamed Auto Tunnel host requires its bootstrap marker");
        }
        i = Objects.requireNonNull(supplier);
        D = Objects.requireNonNull(supplier2);
    }

    public static BlockPos advancePlane(BlockPos blockPos, Vec3d vec3d, Direction direction, boolean bl) {
        return bl && TunnelMotion.forwardDistance(vec3d, Vec3d.ofBottomCenter((Vec3i)blockPos), direction) < 0.12 ? blockPos.method_10093(direction) : blockPos;
    }

    public static int tunnelHeight(String string) {
        return switch (string) {
            case "1x1" -> 1;
            case "3x3" -> 3;
            default -> 2;
        };
    }

    public static List<BlockPos> tunnelCells(BlockPos blockPos, Direction direction, String string) {
        boolean bl = string.equals("3x3");
        int n = AutoTunnel.tunnelHeight(string);
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>(bl ? 9 : n);
        for (int i = 0; i < n; ++i) {
            arrayList.add(blockPos.up(i));
            if (!bl) continue;
            arrayList.add(blockPos.method_10093(direction.rotateYClockwise()).up(i));
            arrayList.add(blockPos.method_10093(direction.rotateYCounterclockwise()).up(i));
        }
        return arrayList;
    }

    public static PlayerInput steeringKeys() {
        AutoTunnel autoTunnel = r;
        if (autoTunnel == null || !autoTunnel.ready()) {
            return null;
        }
        TunnelDig tunnelDig = autoTunnel.n();
        return tunnelDig == null ? null : tunnelDig.steeringKeys();
    }

    public static Vec2f steering() {
        PlayerInput playerInput = AutoTunnel.steeringKeys();
        return playerInput == null ? null : TunnelMotion.vector(playerInput);
    }

    public static boolean dangerousDrop(boolean bl, boolean bl2) {
        return bl && bl2;
    }

    public static boolean clusterNeighbor(BlockPos blockPos, BlockPos blockPos2) {
        return Math.abs((long)blockPos2.getX() - (long)blockPos.getX()) <= 12L && Math.abs((long)blockPos2.getY() - (long)blockPos.getY()) <= 12L && Math.abs((long)blockPos2.getZ() - (long)blockPos.getZ()) <= 12L;
    }

    public static Vec2f steeringVector(float f, Direction direction) {
        double d = Math.toRadians(f - direction.getPositiveHorizontalDegrees());
        return new Vec2f((float)Math.sin(d), (float)Math.cos(d));
    }

    static {
        m = AutoTunnel.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

