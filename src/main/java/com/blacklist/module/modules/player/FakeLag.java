/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.MovementDelayFactory
 *  io.netty.channel.ChannelFutureListener
 *  net.minecraft.network.ClientConnection
 *  net.minecraft.network.packet.Packet
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.network.ClientPlayNetworkHandler
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.player;

import com.blacklist.loader.MovementDelay;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import io.netty.channel.ChannelFutureListener;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public final class FakeLag
extends Module {
    private static FakeLag h;
    private final NumberSetting k = this.addSetting(new NumberSetting("Delay", "Delay native movement and its input state in milliseconds", 200.0, 0.0, 1000.0, 10.0));
    private final BooleanSetting A = this.addSetting(new BooleanSetting("Grim Compatibility", "Hold ping and chunk replies with movement. Off flags on Grim", false));
    private static ClientPlayerEntity c;
    private static ClientWorld T;
    private static ClientPlayNetworkHandler H;
    private static final boolean o;
    private static Supplier<MovementDelay> O;
    private static Supplier<MovementDelay> g;
    private final MovementDelay x;
    private MovementDelay F = this.x = o ? null : new com.blacklist.loader.features.gameplay.m0();
    private final MovementDelay.Host G = new MovementDelay.Host(){

        @Override
        public MinecraftClient client() {
            return mc;
        }

        @Override
        public int delay() {
            return ((Double)FakeLag.this.k.getValue()).intValue();
        }

        @Override
        public boolean compatibility() {
            return (Boolean)FakeLag.this.A.getValue();
        }

        @Override
        public boolean resendMatches(ClientPlayerEntity clientPlayerEntity, ClientWorld clientWorld, ClientPlayNetworkHandler clientPlayNetworkHandler) {
            return c == clientPlayerEntity && T == clientWorld && H == clientPlayNetworkHandler;
        }

        @Override
        public boolean resendPending() {
            return c != null;
        }

        @Override
        public void requestResend(ClientPlayerEntity clientPlayerEntity, ClientWorld clientWorld, ClientPlayNetworkHandler clientPlayNetworkHandler) {
            c = clientPlayerEntity;
            T = clientWorld;
            H = clientPlayNetworkHandler;
        }

        @Override
        public void clearResendFor(ClientPlayerEntity clientPlayerEntity) {
            if (c == clientPlayerEntity) {
                FakeLag.g();
            }
        }
    };

    public FakeLag() {
        super("Fake Lag", "Holds back your movement updates so you look laggy", Category.PLAYER, -1);
        h = this;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public String getStatus() {
        if (!this.isRuntimeActive()) {
            return "Inactive";
        }
        if ((Double)this.k.getValue() == 0.0) {
            return "No delay";
        }
        MovementDelay movementDelay = this.i();
        return movementDelay == null ? "Waiting for the feature to load" : movementDelay.status();
    }

    public static boolean active() {
        return h != null && h.isRuntimeActive();
    }

    private MovementDelay S() {
        MovementDelay movementDelay;
        if (!o) {
            return this.x;
        }
        MovementDelay movementDelay2 = movementDelay = O == null ? null : O.get();
        if (movementDelay != this.F) {
            this.F = movementDelay;
            if (movementDelay != null) {
                BlacklistLog.debug("FakeLag", "Delayed movement stream attached", new Object[0]);
                movementDelay.enable(this.G);
            }
        }
        return movementDelay;
    }

    private MovementDelay i() {
        if (!o) {
            return this.x;
        }
        MovementDelay movementDelay = g == null ? null : g.get();
        return movementDelay != null && movementDelay == this.F ? movementDelay : null;
    }

    public static void useStreamedLag(Supplier<MovementDelay> supplier, Supplier<MovementDelay> supplier2) {
        if (!o) {
            throw new IllegalStateException("The streamed Fake Lag host requires its bootstrap marker");
        }
        O = Objects.requireNonNull(supplier);
        g = Objects.requireNonNull(supplier2);
    }

    @Override
    public void onEnable() {
        MovementDelay movementDelay = this.i();
        if (movementDelay != null) {
            movementDelay.enable(this.G);
        }
    }

    @Override
    public void onDisable() {
        MovementDelay movementDelay = this.i();
        if (movementDelay != null) {
            movementDelay.disable(this.G);
        }
    }

    @Override
    public void onTick() {
        MovementDelay movementDelay = this.S();
        if (movementDelay != null) {
            movementDelay.tick(this.G);
        }
    }

    private static void g() {
        c = null;
        T = null;
        H = null;
    }

    public static void onContextChanged() {
        FakeLag.g();
    }

    public static boolean consumePositionResend(ClientPlayerEntity clientPlayerEntity) {
        if (c == null) {
            return false;
        }
        if (c != clientPlayerEntity || FakeLag.getMc() == null || FakeLag.getMc().player != clientPlayerEntity || FakeLag.getMc().world != T || FakeLag.getMc().getNetworkHandler() != H) {
            FakeLag.g();
            return false;
        }
        FakeLag.g();
        return true;
    }

    public static boolean intercept(ClientConnection clientConnection, Packet<?> packet, ChannelFutureListener channelFutureListener, boolean bl) {
        FakeLag fakeLag = h;
        MinecraftClient minecraftClient = FakeLag.getMc();
        if (fakeLag == null || minecraftClient == null || !minecraftClient.isOnThread() || !fakeLag.isRuntimeActive()) {
            return false;
        }
        MovementDelay movementDelay = fakeLag.i();
        return movementDelay != null && movementDelay.intercept(fakeLag.G, clientConnection, packet, channelFutureListener, bl);
    }

    public static void onPositionCorrection(ClientPlayerEntity clientPlayerEntity) {
        FakeLag fakeLag = h;
        if (fakeLag == null || !fakeLag.isRuntimeActive()) {
            return;
        }
        MovementDelay movementDelay = fakeLag.i();
        if (movementDelay != null) {
            movementDelay.corrected(fakeLag.G, clientPlayerEntity);
        }
    }

    static {
        o = FakeLag.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

