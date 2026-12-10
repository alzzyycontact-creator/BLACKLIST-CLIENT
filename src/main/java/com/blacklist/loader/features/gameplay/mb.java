/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.FallReports
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.loader.FallReports;
import com.blacklist.render.BlacklistLog;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.server.MinecraftServer;

public final class mb
implements FallReports {
    private static final String l = "No Fall";
    private static final double q = 0.5;
    private volatile int i;
    private ClientPlayerEntity z;
    private double m;
    private boolean d;
    private int H;
    private double G;
    private boolean s;
    private Packet<?> J;

    public boolean report(ClientPlayerEntity clientPlayerEntity, boolean bl, BooleanSupplier booleanSupplier) {
        boolean bl2;
        if (clientPlayerEntity != this.z) {
            this.w(clientPlayerEntity);
        }
        double d2 = clientPlayerEntity.fallDistance;
        this.G = Math.max(this.G, d2);
        this.d = false;
        boolean bl3 = bl2 = bl || clientPlayerEntity.isTouchingWater() || clientPlayerEntity.isInLava() || clientPlayerEntity.isClimbing() || clientPlayerEntity.hasVehicle() || clientPlayerEntity.getAbilities().flying || !clientPlayerEntity.isAlive();
        if (bl2) {
            this.Z(bl ? "landed" : "ended");
            this.m = 0.0;
            return bl;
        }
        if (d2 < this.m) {
            this.m = 0.0;
        }
        if (!booleanSupplier.getAsBoolean() || this.s || clientPlayerEntity.isGliding()) {
            return false;
        }
        double d3 = clientPlayerEntity.getAttributeValue(EntityAttributes.SAFE_FALL_DISTANCE) - 0.5;
        if (d2 - this.m <= d3) {
            return false;
        }
        this.m = d2;
        this.d = true;
        ++this.H;
        if (this.H == 1) {
            BlacklistLog.debug((String)l, (String)"Ground report sent after {} blocks of fall", (Object[])new Object[]{mb.Q(d2)});
        }
        return true;
    }

    public boolean holdGlideStart(Packet<?> packet) {
        ClientCommandC2SPacket clientCommandC2SPacket;
        if (!this.d || this.J != null || !(packet instanceof ClientCommandC2SPacket) || (clientCommandC2SPacket = (ClientCommandC2SPacket)packet).getMode() != ClientCommandC2SPacket.Mode.START_FALL_FLYING || MinecraftClient.getInstance().player != this.z) {
            return false;
        }
        this.J = packet;
        return true;
    }

    public void afterPositionSent(ClientPlayerEntity clientPlayerEntity) {
        if (this.J == null) {
            return;
        }
        Packet<?> packet = this.J;
        this.J = null;
        if (clientPlayerEntity != this.z || clientPlayerEntity.networkHandler == null) {
            return;
        }
        clientPlayerEntity.networkHandler.sendPacket(packet);
        BlacklistLog.debug((String)l, (String)"Glide start sent after the airborne report, so the server accepts it", (Object[])new Object[0]);
    }

    public void corrected(ClientPlayerEntity clientPlayerEntity) {
        if (clientPlayerEntity == null || clientPlayerEntity != this.z || this.H == 0 || this.s) {
            return;
        }
        this.s = true;
        this.d = false;
        BlacklistLog.info((String)l, (String)"Server corrected your position after {} ground report(s) this fall, likely an anticheat (Grim flags airborne ground reports and keeps the damage); real reports until you land", (Object[])new Object[]{this.H});
    }

    public boolean correctedFall() {
        return this.s;
    }

    public void restart() {
        ++this.i;
    }

    public void close() {
        if (this.J != null) {
            ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
            if (clientPlayerEntity != null) {
                this.afterPositionSent(clientPlayerEntity);
            }
            this.J = null;
        }
        this.restart();
    }

    public void tick(MinecraftServer minecraftServer, UUID uUID) {
        int n2 = this.i;
        minecraftServer.execute(() -> {
            ServerPlayerEntity serverPlayerEntity = minecraftServer.getPlayerManager().getPlayer(uUID);
            if (this.i == n2 && serverPlayerEntity != null && serverPlayerEntity.isAlive()) {
                serverPlayerEntity.fallDistance = 0.0;
            }
        });
    }

    private void Z(String string) {
        if (this.H > 0 || this.s) {
            BlacklistLog.info((String)l, (String)"Fall {} after {} blocks: {} ground report(s){}", (Object[])new Object[]{string, mb.Q(this.G), this.H, this.s ? ", stopped by a server correction" : ""});
        }
        this.H = 0;
        this.G = 0.0;
        this.s = false;
    }

    private void w(ClientPlayerEntity clientPlayerEntity) {
        this.z = clientPlayerEntity;
        this.m = 0.0;
        this.d = false;
        this.H = 0;
        this.G = 0.0;
        this.s = false;
        this.J = null;
    }

    private static double Q(double d2) {
        return (double)Math.round(d2 * 10.0) / 10.0;
    }
}

