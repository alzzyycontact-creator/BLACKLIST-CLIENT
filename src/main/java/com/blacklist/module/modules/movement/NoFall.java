/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.FallReportFactory
 *  net.minecraft.server.integrated.IntegratedServer
 *  net.minecraft.network.packet.Packet
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.server.MinecraftServer
 */
package com.blacklist.module.modules.movement;

import com.blacklist.loader.FallReports;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.network.packet.Packet;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.server.MinecraftServer;

public class NoFall
extends Module {
    private static final String v = "No Fall";
    private static final boolean Y = NoFall.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<FallReports> G;
    private static Supplier<FallReports> h;
    private static NoFall O;
    private final FallReports d;
    private FallReports c;

    public NoFall() {
        super("NoFall", "Tries to cut down fall damage", Category.MOVEMENT, -1);
        this.c = this.d = Y ? null : new com.blacklist.loader.features.gameplay.mb();
        O = this;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    private FallReports P() {
        FallReports fallReports;
        if (!Y) {
            return this.d;
        }
        FallReports fallReports2 = fallReports = G == null ? null : G.get();
        if (fallReports != this.c) {
            this.c = fallReports;
            if (fallReports != null) {
                BlacklistLog.debug(v, "Ground reports attached", new Object[0]);
            }
        }
        return fallReports;
    }

    private FallReports N() {
        return Y ? (h == null ? null : h.get()) : this.d;
    }

    public static void useStreamedReports(Supplier<FallReports> supplier, Supplier<FallReports> supplier2) {
        if (!Y) {
            throw new IllegalStateException("The streamed NoFall host requires its bootstrap marker");
        }
        G = Objects.requireNonNull(supplier);
        h = Objects.requireNonNull(supplier2);
    }

    public static boolean groundReport(boolean bl) {
        NoFall noFall = O;
        ClientPlayerEntity clientPlayerEntity = NoFall.getMc().player;
        if (noFall == null || clientPlayerEntity == null) {
            return bl;
        }
        FallReports fallReports = noFall.P();
        return fallReports == null ? bl : fallReports.report(clientPlayerEntity, bl, noFall::isRuntimeActive);
    }

    public static boolean holdGlideStart(Packet<?> packet) {
        NoFall noFall = O;
        if (noFall == null) {
            return false;
        }
        FallReports fallReports = noFall.N();
        return fallReports != null && fallReports.holdGlideStart(packet);
    }

    public static void afterPositionSent(ClientPlayerEntity clientPlayerEntity) {
        NoFall noFall = O;
        if (noFall == null) {
            return;
        }
        FallReports fallReports = noFall.N();
        if (fallReports != null) {
            fallReports.afterPositionSent(clientPlayerEntity);
        }
    }

    public static void onPositionCorrection(ClientPlayerEntity clientPlayerEntity) {
        NoFall noFall = O;
        if (noFall == null || clientPlayerEntity == null) {
            return;
        }
        FallReports fallReports = noFall.N();
        if (fallReports != null) {
            fallReports.corrected(clientPlayerEntity);
        }
    }

    @Override
    public String getStatus() {
        if (!this.isRuntimeActive()) {
            return "Inactive";
        }
        FallReports fallReports = this.N();
        return fallReports != null && fallReports.correctedFall() ? "Paused until landing (server corrected position)" : "Fall protection active";
    }

    @Override
    public void onEnable() {
        FallReports fallReports = this.N();
        if (fallReports != null) {
            fallReports.restart();
        }
    }

    @Override
    public void onDisable() {
        FallReports fallReports = this.N();
        if (fallReports != null) {
            fallReports.restart();
        }
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            return;
        }
        IntegratedServer integratedServer = mc.getServer();
        if (integratedServer == null) {
            return;
        }
        FallReports fallReports = this.P();
        if (fallReports != null) {
            fallReports.tick((MinecraftServer)integratedServer, NoFall.mc.player.getUuid());
        }
    }
}

