/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.BacktrackFactory
 *  io.netty.channel.ChannelFutureListener
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.minecraft.network.PacketApplyBatcher
 *  net.minecraft.client.render.DrawStyle
 *  net.minecraft.world.debug.gizmo.GizmoDrawing
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.math.Box
 *  net.minecraft.network.ClientConnection
 *  net.minecraft.network.listener.PacketListener
 *  net.minecraft.network.packet.Packet
 *  net.minecraft.network.NetworkThreadUtils
 *  net.minecraft.network.packet.s2c.common.CustomPayloadS2CPacket
 *  net.minecraft.network.packet.s2c.common.DisconnectS2CPacket
 *  net.minecraft.network.packet.s2c.common.KeepAliveS2CPacket
 *  net.minecraft.network.packet.s2c.query.PingResultS2CPacket
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.network.packet.s2c.play.EndCombatS2CPacket
 *  net.minecraft.network.packet.s2c.play.EnterCombatS2CPacket
 *  net.minecraft.client.network.ClientPlayNetworkHandler
 *  net.minecraft.network.packet.s2c.play.BundleS2CPacket
 *  net.minecraft.network.packet.s2c.play.ChunkSentS2CPacket
 *  net.minecraft.network.packet.s2c.play.StartChunkSendS2CPacket
 *  net.minecraft.network.packet.s2c.play.DebugSampleS2CPacket
 */
package com.blacklist.module.modules.combat;

import com.blacklist.control.CombatServices;
import com.blacklist.loader.PacketBacktrack;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import io.netty.channel.ChannelFutureListener;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.network.PacketApplyBatcher;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.NetworkThreadUtils;
import net.minecraft.network.packet.s2c.common.CustomPayloadS2CPacket;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.common.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.query.PingResultS2CPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.s2c.play.EndCombatS2CPacket;
import net.minecraft.network.packet.s2c.play.EnterCombatS2CPacket;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.BundleS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkSentS2CPacket;
import net.minecraft.network.packet.s2c.play.StartChunkSendS2CPacket;
import net.minecraft.network.packet.s2c.play.DebugSampleS2CPacket;

public final class Backtrack
extends Module {
    private static Backtrack h;
    private final ModeSetting m = this.addSetting(new ModeSetting("Version", "Packet delay algorithm", "New", "Old", "New"));
    private final NumberSetting H = this.addSetting(new NumberSetting("Range Min", "Lower bound of the box distance to the target", 1.0, 0.0, 10.0, 0.1));
    private final NumberSetting u = this.addSetting(new NumberSetting("Range Max", "Upper bound of the box distance to the target", 3.0, 0.0, 10.0, 0.1));
    private final NumberSetting n = this.addSetting(new NumberSetting("Delay Min", "Shortest hold window in milliseconds", 280.0, 0.0, 2000.0, 1.0));
    private final NumberSetting F = this.addSetting(new NumberSetting("Delay Max", "Longest hold window in milliseconds", 480.0, 0.0, 2000.0, 1.0));
    private final NumberSetting g = this.addSetting(new NumberSetting("Next Backtrack Delay Min", "Shortest wait before the next window in milliseconds", 0.0, 0.0, 2000.0, 1.0));
    private final NumberSetting W = this.addSetting(new NumberSetting("Next Backtrack Delay Max", "Longest wait before the next window in milliseconds", 10.0, 0.0, 2000.0, 1.0));
    private final NumberSetting d = this.addSetting(new NumberSetting("Tracking Buffer", "Keep windows available after the target leaves range, in milliseconds", 500.0, 0.0, 2000.0, 1.0));
    private final NumberSetting p = this.addSetting(new NumberSetting("Chance", "Chance that an attack allows windows, in percent", 50.0, 0.0, 100.0, 1.0));
    private final BooleanSetting L = this.addSetting(new BooleanSetting("Pause On Hurt Time", "Skip windows while the target is hurt", false));
    private final NumberSetting D = this.addSetting(new NumberSetting("Hurt Time", "Target hurt time that pauses windows", 3.0, 0.0, 10.0, 1.0));
    private final ModeSetting N = this.addSetting(new ModeSetting("Target Mode", "Use the attacked entity or the nearest one in range", "Attack", "Attack", "Range"));
    private final NumberSetting b = this.addSetting(new NumberSetting("Time Since Last Attack", "How long an attack keeps windows available, in milliseconds", 1000.0, 0.0, 5000.0, 1.0));
    private final BooleanSetting R = this.addSetting(new BooleanSetting("Release Out Of Reach", "Release held packets as soon as the target's server position is too far to hit", true));
    private final NumberSetting c = this.addSetting(new NumberSetting("Release Distance", "Server position distance from your eyes that releases held packets. Vanilla ignores hits past 6", 6.0, 1.0, 10.0, 0.1));
    final ModeSetting esp = this.addSetting(new ModeSetting("ESP", "Draw the target's server position", "Box", "Box", "Wireframe", "Fill", "None"));
    final ColorSetting color = this.addSetting(new ColorSetting("Color", "Server position box color", -1));
    final ColorSetting gradient = this.addSetting(new ColorSetting("Gradient", "Second ESP color, blended toward the top", -6862849));
    final BooleanSetting ghostModel = this.addSetting(new BooleanSetting("Ghost Model", "Draw a hologram of the target at its server position", true));
    final BooleanSetting tether = this.addSetting(new BooleanSetting("Tether", "Link the displayed target to its server position", true));
    final BooleanSetting bloom = this.addSetting(new BooleanSetting("Bloom", "Glow pass for the ESP", true));
    private final BooleanSetting o = this.addSetting(new BooleanSetting("Through Walls", "Keep a faint outline visible behind blocks", true));
    private final NumberSetting i = this.addSetting(new NumberSetting("New Range Min", "Lower bound of the distance to the target player", 0.0, 0.0, 10.0, 0.01));
    private final NumberSetting S = this.addSetting(new NumberSetting("New Range Max", "Upper bound of the distance to the target player", 10.0, 0.0, 10.0, 0.01));
    private final NumberSetting T = this.addSetting(new NumberSetting("New Delay", "How long each held update waits, in milliseconds", 15000.0, 0.0, 15000.0, 1.0));
    private final BooleanSetting r = this.addSetting(new BooleanSetting("Only Attack", "Release held updates when the target moves closer", true));
    final PacketBacktrack.Settings settings = new PacketBacktrack.Settings(this, this.m, this.H, this.u, this.n, this.F, this.g, this.W, this.d, this.p, this.L, this.D, this.N, this.b, this.R, this.c, this.i, this.S, this.T, this.r);
    private static final boolean G;
    private static Supplier<PacketBacktrack> A;
    private static Supplier<PacketBacktrack> B;
    PacketBacktrack localBacktrack;
    private PacketBacktrack C;
    private volatile int U;

    public Backtrack() {
        super("Backtrack", "Keeps players at an older position for a moment so you can still hit them", Category.COMBAT, -1);
        h = this;
        if (!G) {
            this.localBacktrack = null;
        }
        this.H.rangeWith(this.u).label("Range");
        this.n.rangeWith(this.F).label("Delay");
        this.g.rangeWith(this.W).label("Next Backtrack Delay");
        this.i.rangeWith(this.S).label("New Range");
        this.d.decimalUnit("ms");
        this.p.decimalUnit("%");
        this.D.decimalUnit("");
        this.b.decimalUnit("ms").label("Last Attack Time To Work");
        this.T.decimalUnit("ms");
        for (Setting setting : new Setting[]{this.H, this.u, this.n, this.F, this.g, this.W, this.d, this.p, this.L, this.N, this.b}) {
            setting.visibleWhen(() -> this.m.is("Old"));
        }
        this.D.visibleWhen(() -> this.m.is("Old") && (Boolean)this.L.getValue() != false);
        this.c.visibleWhen(this.R::getValue);
        for (Setting setting : new Setting[]{this.color, this.gradient, this.ghostModel, this.tether, this.bloom, this.o}) {
            setting.visibleWhen(() -> !this.esp.is("None"));
        }
        for (Setting setting : new Setting[]{this.i, this.S, this.T, this.r}) {
            setting.visibleWhen(() -> this.m.is("New"));
        }
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(worldRenderContext -> this.h());
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public String getStatus() {
        Entity entity2;
        if (!this.isRuntimeActive()) {
            return "Inactive";
        }
        PacketBacktrack packetBacktrack = this.F();
        Entity entity3 = entity2 = packetBacktrack == null ? null : packetBacktrack.target();
        if (entity2 == null) {
            return "Waiting for target";
        }
        int n = packetBacktrack.held();
        return "Tracking " + entity2.getName().getString() + (String)(n > 0 ? " \u00b7 " + n + " held" : "");
    }

    @Override
    public void onEnable() {
        PacketBacktrack packetBacktrack = this.F();
        if (packetBacktrack != null) {
            packetBacktrack.enable(this.settings);
        }
        this.C = packetBacktrack;
        CombatServices.backtrackEspClear(this);
        this.V();
    }

    @Override
    public void onDisable() {
        this.U = 0;
        PacketBacktrack packetBacktrack = this.F();
        if (packetBacktrack != null) {
            packetBacktrack.disable(this.settings);
        }
        CombatServices.backtrackEspClear(this);
    }

    private void V() {
        PacketBacktrack packetBacktrack = this.F();
        this.U = !this.isRuntimeActive() || packetBacktrack == null ? 0 : packetBacktrack.routing(this.settings);
    }

    public static void routeOffThread(Packet<?> packet, PacketListener packetListener) {
        Backtrack backtrack = h;
        if (backtrack == null || backtrack.U == 0 || !(packetListener instanceof ClientPlayNetworkHandler)) {
            return;
        }
        ClientPlayNetworkHandler clientPlayNetworkHandler = (ClientPlayNetworkHandler)packetListener;
        MinecraftClient minecraftClient = Backtrack.getMc();
        if (minecraftClient == null || minecraftClient.isOnThread()) {
            return;
        }
        if (!(backtrack.U != 1 ? packet instanceof DisconnectS2CPacket : Backtrack.offThread(packet))) {
            return;
        }
        NetworkThreadUtils.forceMainThread((Packet)packet, (PacketListener)clientPlayNetworkHandler, (PacketApplyBatcher)minecraftClient.getPacketApplyBatcher());
    }

    static boolean offThread(Packet<?> packet) {
        return packet instanceof KeepAliveS2CPacket || packet instanceof DisconnectS2CPacket || packet instanceof CustomPayloadS2CPacket || packet instanceof StartChunkSendS2CPacket || packet instanceof ChunkSentS2CPacket || packet instanceof DebugSampleS2CPacket || packet instanceof EnterCombatS2CPacket || packet instanceof EndCombatS2CPacket || packet instanceof PingResultS2CPacket;
    }

    public static boolean holdingIncoming() {
        Backtrack backtrack = h;
        PacketBacktrack packetBacktrack = backtrack == null ? null : backtrack.F();
        return packetBacktrack != null && packetBacktrack.holding();
    }

    public static boolean replaying() {
        Backtrack backtrack = h;
        PacketBacktrack packetBacktrack = backtrack == null ? null : backtrack.F();
        return packetBacktrack != null && packetBacktrack.replaying();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean intercept(Packet<?> packet, PacketListener packetListener, Runnable runnable) {
        Backtrack backtrack = h;
        MinecraftClient minecraftClient = Backtrack.getMc();
        if (backtrack == null || Backtrack.replaying() || !minecraftClient.isOnThread() || packet instanceof BundleS2CPacket || !(packetListener instanceof ClientPlayNetworkHandler) || packetListener != minecraftClient.getNetworkHandler() || !backtrack.isRuntimeActive()) {
            return false;
        }
        try {
            PacketBacktrack packetBacktrack = backtrack.H();
            boolean bl = packetBacktrack != null && packetBacktrack.receive(backtrack.settings, packet, runnable);
            return bl;
        }
        finally {
            backtrack.V();
        }
    }

    public static boolean holdOutgoing(ClientConnection clientConnection, Packet<?> packet, ChannelFutureListener channelFutureListener, boolean bl) {
        Backtrack backtrack = h;
        MinecraftClient minecraftClient = Backtrack.getMc();
        if (backtrack == null || Backtrack.replaying() || minecraftClient == null || !minecraftClient.isOnThread() || !backtrack.isRuntimeActive() || minecraftClient.player == null || minecraftClient.world == null || minecraftClient.getNetworkHandler() == null || minecraftClient.isInSingleplayer() || clientConnection != minecraftClient.getNetworkHandler().getConnection()) {
            return false;
        }
        PacketBacktrack packetBacktrack = backtrack.H();
        return packetBacktrack != null && packetBacktrack.holdOutgoing(backtrack.settings, clientConnection, packet, channelFutureListener, bl);
    }

    public static boolean bypassesOutgoing() {
        Backtrack backtrack = h;
        PacketBacktrack packetBacktrack = backtrack == null ? null : backtrack.F();
        return packetBacktrack != null && packetBacktrack.releasingPongs();
    }

    public static void attacked(Entity entity2) {
        Backtrack backtrack = h;
        if (backtrack == null || entity2 == null || !backtrack.isRuntimeActive() || !backtrack.isInGame()) {
            return;
        }
        try {
            PacketBacktrack packetBacktrack = backtrack.H();
            if (packetBacktrack != null) {
                packetBacktrack.attacked(backtrack.settings, entity2);
            }
        }
        finally {
            backtrack.V();
        }
    }

    @Override
    public void onTick() {
        try {
            PacketBacktrack packetBacktrack = this.H();
            if (packetBacktrack != null) {
                packetBacktrack.tick(this.settings);
            }
        }
        finally {
            this.V();
        }
    }

    private PacketBacktrack H() {
        PacketBacktrack packetBacktrack;
        if (!G) {
            return this.T();
        }
        PacketBacktrack packetBacktrack2 = packetBacktrack = A == null ? null : A.get();
        if (packetBacktrack != null && packetBacktrack != this.C) {
            this.C = packetBacktrack;
            packetBacktrack.enable(this.settings);
        }
        return packetBacktrack;
    }

    private PacketBacktrack F() {
        return G ? (B == null ? null : B.get()) : this.T();
    }

    private PacketBacktrack T() {
        if (this.localBacktrack == null) {
            this.localBacktrack = null;
        }
        return this.localBacktrack;
    }

    public static void useStreamedBacktrack(Supplier<PacketBacktrack> supplier, Supplier<PacketBacktrack> supplier2) {
        if (!G) {
            throw new IllegalStateException("The streamed Backtrack host requires its bootstrap marker");
        }
        A = Objects.requireNonNull(supplier);
        B = Objects.requireNonNull(supplier2);
    }

    private void h() {
        Box box2;
        Entity entity2;
        PacketBacktrack packetBacktrack = this.F();
        Entity entity3 = entity2 = packetBacktrack == null ? null : packetBacktrack.target();
        if (!this.isRuntimeActive() || !this.isInGame() || entity2 == null || this.esp.is("None")) {
            return;
        }
        boolean bl = CombatServices.backtrackLuminous();
        Box box3 = bl ? CombatServices.backtrackGhost(this, entity2) : null;
        Box box4 = box2 = box3 != null ? box3 : packetBacktrack.serverBox(this.settings);
        if (box2 == null) {
            return;
        }
        int n = (Integer)this.color.getValue() & 0xFFFFFF;
        if (!bl) {
            int n2 = this.esp.is("Fill") ? 0 : 0xE1000000 | n;
            int n3 = this.esp.is("Wireframe") ? 0 : 0x2D000000 | n;
            GizmoDrawing.box((Box)box2, (DrawStyle)DrawStyle.filledAndStroked((int)n2, (float)1.0f, (int)n3)).ignoreOcclusion();
        } else if (((Boolean)this.o.getValue()).booleanValue()) {
            int n4 = this.esp.is("Fill") ? 0 : 0x46000000 | n;
            int n5 = this.esp.is("Fill") ? 0x1E000000 | n : 0;
            GizmoDrawing.box((Box)box2, (DrawStyle)DrawStyle.filledAndStroked((int)n4, (float)1.0f, (int)n5)).ignoreOcclusion();
        }
    }

    static {
        G = Backtrack.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

