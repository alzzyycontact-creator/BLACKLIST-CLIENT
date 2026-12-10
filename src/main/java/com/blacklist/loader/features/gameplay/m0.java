/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.MovementDelay
 *  com.blacklist.loader.MovementDelay$Host
 *  com.blacklist.render.BlacklistLog
 *  io.netty.channel.ChannelFutureListener
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.loader.MovementDelay;
import com.blacklist.loader.features.gameplay.q;
import com.blacklist.render.BlacklistLog;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.AcknowledgeChunksC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientTickEndC2SPacket;

public final class m0
implements MovementDelay {
    public static final int K = 256;
    private static final int C = 10;
    private static final double Z = 1.0E-6;
    private final q O = new q(256);
    private MovementDelay.Host d;
    private ClientPlayNetworkHandler b;
    private ClientWorld o;
    private ClientPlayerEntity N;
    private int E;
    private boolean H;
    private long U;
    private boolean t;
    private int l;
    private boolean z;
    private boolean x;
    private int j;
    private int B;
    private int w;
    private boolean m;

    public static boolean l(Packet<?> packet2) {
        return packet2 instanceof PlayerMoveC2SPacket || packet2 instanceof PlayerInputC2SPacket || packet2 instanceof ClientCommandC2SPacket;
    }

    private static boolean J(Packet<?> packet2) {
        return packet2 instanceof CommonPongC2SPacket || packet2 instanceof AcknowledgeChunksC2SPacket;
    }

    public static boolean O(Packet<?> packet2) {
        return !m0.l(packet2) && !(packet2 instanceof ClientTickEndC2SPacket) && !(packet2 instanceof KeepAliveC2SPacket) && !m0.J(packet2);
    }

    public String status() {
        return this.x ? "Recovery: stand still" : (this.l < 2 ? "Settling" : (this.t ? "Resyncing" : this.O.x() + " held"));
    }

    public void enable(MovementDelay.Host host) {
        this.d = host;
        MinecraftClient minecraftClient = host.client();
        this.O.C();
        this.B = 0;
        this.z = false;
        this.m = false;
        this.w = 0;
        this.x = false;
        this.j = 0;
        this.b = minecraftClient.getNetworkHandler();
        this.o = minecraftClient.world;
        this.N = minecraftClient.player;
        this.E = host.delay();
        this.H = host.compatibility();
        this.l = 2;
        this.t = host.resendMatches(this.N, this.o, this.b);
        BlacklistLog.info((String)"FakeLag", (String)"Enabled; outgoing delay={} ms, compatibility={}, capacity={}; native packet values and FIFO order retained", (Object[])new Object[]{this.E, this.H, 256});
    }

    private boolean n() {
        MinecraftClient minecraftClient = this.d == null ? null : this.d.client();
        return this.b != null && minecraftClient != null && minecraftClient.getNetworkHandler() == this.b && this.b.getConnection().isOpen();
    }

    private boolean P() {
        MinecraftClient minecraftClient = this.d.client();
        return this.n() && minecraftClient.world == this.o && minecraftClient.player == this.N && this.N != null && this.N.isAlive();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void disable(MovementDelay.Host host) {
        this.d = host;
        try {
            if (this.P()) {
                int n2 = this.O.x();
                int n3 = this.B;
                this.w("Stopped; preserve live trajectory");
                if (n2 > 0) {
                    BlacklistLog.info((String)"FakeLag", (String)"Stopped; released {} queued packets including {} movement reports in FIFO order; no new position resend", (Object[])new Object[]{n2, n3});
                }
                if (this.w > 0) {
                    BlacklistLog.info((String)"FakeLag", (String)"Activation summary: {} early in-order releases at interactions, setting changes or capacity; no movement dropped", (Object[])new Object[]{this.w});
                }
            } else {
                this.Q("Stopped after session change");
            }
        }
        finally {
            if (!this.P()) {
                host.clearResendFor(this.N);
            }
            this.O.C();
            this.B = 0;
            this.b = null;
            this.o = null;
            this.N = null;
            this.t = false;
            this.l = 0;
            this.x = false;
            this.j = 0;
        }
    }

    public void close() {
        if (this.d != null && this.b != null) {
            this.disable(this.d);
        }
    }

    public void tick(MovementDelay.Host host) {
        this.d = host;
        if (!this.P()) {
            this.w("Player or world changed; retain live pong replies");
            return;
        }
        this.e();
        if (this.x) {
            Vec3d vec3d = this.N.getVelocity();
            if (!this.N.isOnGround() || vec3d.horizontalLengthSquared() > 1.0E-6) {
                this.j = 0;
                return;
            }
            if (++this.j < 10) {
                return;
            }
            this.x = false;
            this.l = 0;
            BlacklistLog.info((String)"FakeLag", (String)"Correction recovery complete; resuming {} ms delay after grounded settling", (Object[])new Object[]{this.E});
        }
        this.l = Math.min(2, this.l + 1);
        this.O.V(System.nanoTime(), false, this::n);
        if (this.O.x() == 0) {
            this.B = 0;
        }
    }

    private void e() {
        int n2 = this.d.delay();
        boolean bl = this.d.compatibility();
        if (n2 == this.E && bl == this.H) {
            return;
        }
        this.H("Settings changed");
        this.E = n2;
        this.H = bl;
    }

    private void w(String string) {
        int n2 = this.O.x();
        this.O.V(System.nanoTime(), true, this::n);
        this.B = 0;
        if (n2 > 0) {
            BlacklistLog.debug((String)"FakeLag", (String)"Released or discarded {} held packets: {}", (Object[])new Object[]{n2, string});
        }
    }

    private void H(String string) {
        if (this.O.x() == 0) {
            return;
        }
        ++this.w;
        if (!this.m) {
            this.m = true;
            BlacklistLog.info((String)"FakeLag", (String)"Released {} held packets in order before continuing ({}); movement is never dropped at these boundaries", (Object[])new Object[]{this.O.x(), string});
        }
        this.w(string);
    }

    private void Q(String string) {
        ++this.U;
        if (this.B > 0 && this.P()) {
            this.d.requestResend(this.N, this.o, this.b);
            this.t = true;
        }
        this.w(string);
    }

    public boolean intercept(MovementDelay.Host host, ClientConnection clientConnection, Packet<?> packet2, ChannelFutureListener channelFutureListener, boolean bl) {
        boolean bl2;
        PlayerMoveC2SPacket playerMoveC2SPacket;
        this.d = host;
        if (this.O.X()) {
            return false;
        }
        if (!this.P()) {
            this.w("Player or world changed; retain live pong replies");
            return false;
        }
        if (clientConnection != this.b.getConnection()) {
            return false;
        }
        this.e();
        long l5 = System.nanoTime();
        if (this.x && packet2 instanceof PlayerMoveC2SPacket && !(playerMoveC2SPacket = (PlayerMoveC2SPacket)packet2).isOnGround()) {
            this.j = 0;
        }
        if (this.x || this.l < 2 || this.t) {
            if (packet2 instanceof ClientTickEndC2SPacket && !host.resendPending()) {
                this.t = false;
            }
            return false;
        }
        this.O.V(l5, false, this::n);
        if (this.O.x() == 0) {
            this.B = 0;
        }
        boolean bl3 = bl2 = packet2 instanceof ClientTickEndC2SPacket || this.H && m0.J(packet2);
        if (!m0.l(packet2) && !bl2) {
            if (m0.O(packet2)) {
                this.H(packet2.getClass().getSimpleName());
            }
            return false;
        }
        if (this.E == 0) {
            return false;
        }
        long l9 = this.U;
        if (!this.O.b(l5, (long)this.E * 1000000L, () -> {
            if (packet2 instanceof PlayerMoveC2SPacket) {
                this.B = Math.max(0, this.B - 1);
            }
            if (m0.J(packet2) || this.P() && (!(packet2 instanceof PlayerMoveC2SPacket) || l9 == this.U)) {
                clientConnection.send(packet2, channelFutureListener, bl);
            }
        })) {
            this.H("Capacity reached");
            return false;
        }
        if (packet2 instanceof PlayerMoveC2SPacket) {
            ++this.B;
            if (!this.z) {
                this.z = true;
                BlacklistLog.info((String)"FakeLag", (String)"Holding native movement at {} ms; input, sprint changes and airborne reports keep their original order", (Object[])new Object[]{this.E});
            }
        }
        return true;
    }

    public void corrected(MovementDelay.Host host, ClientPlayerEntity clientPlayerEntity) {
        this.d = host;
        if (clientPlayerEntity != this.N) {
            return;
        }
        boolean bl = !this.x;
        this.x = true;
        this.j = 0;
        this.l = 0;
        this.Q("Server position correction; discard rejected movement");
        if (bl) {
            BlacklistLog.info((String)"FakeLag", (String)"Server position correction at {} ms delay; enabled preference retained, native packets pass until {} stationary grounded ticks", (Object[])new Object[]{this.E, 10});
        }
    }
}

