/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.InteractionController
 *  com.blacklist.loader.RangeLease
 */
package com.blacklist.loader.features.combat;

import com.blacklist.control.InteractionController;
import com.blacklist.loader.RangeLease;
import com.blacklist.loader.features.combat.sn;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.server.MinecraftServer;

public final class p
implements RangeLease {
    private final sn S = new sn();
    private final sn z = new sn();
    private z D;

    public void apply(ClientPlayerEntity clientPlayerEntity, ClientWorld clientWorld, double d2, double d3, boolean bl, MinecraftServer minecraftServer) {
        double d4 = d2;
        if (bl) {
            double d5 = d4;
            for (Entity entity : clientWorld.getEntities()) {
                if (entity == clientPlayerEntity || !entity.isAlive() || !entity.canHit()) continue;
                d5 = Math.min(d5, InteractionController.distance((Entity)entity) + 0.5);
            }
            d4 = Math.max(3.0, d5);
        }
        this.S.j(clientPlayerEntity.getAttributeInstance(EntityAttributes.ENTITY_INTERACTION_RANGE), d4);
        this.z.j(clientPlayerEntity.getAttributeInstance(EntityAttributes.BLOCK_INTERACTION_RANGE), d3);
        if (minecraftServer == null) {
            this.X();
            return;
        }
        if (this.D == null || this.D.Z != minecraftServer) {
            this.X();
            this.D = new z(minecraftServer);
        }
        z z2 = this.D;
        UUID uUID = clientPlayerEntity.getUuid();
        double d6 = d4;
        double d7 = d3;
        minecraftServer.execute(() -> {
            ServerPlayerEntity serverPlayerEntity = minecraftServer.getPlayerManager().getPlayer(uUID);
            if (!z2.A || serverPlayerEntity == null || !serverPlayerEntity.isAlive()) {
                z2.z();
                return;
            }
            z2.a.j(serverPlayerEntity.getAttributeInstance(EntityAttributes.ENTITY_INTERACTION_RANGE), d6);
            z2.M.j(serverPlayerEntity.getAttributeInstance(EntityAttributes.BLOCK_INTERACTION_RANGE), d7);
        });
    }

    public void release() {
        this.S.release();
        this.z.release();
        this.X();
    }

    private void X() {
        z z2 = this.D;
        this.D = null;
        if (z2 != null) {
            z2.A = false;
            z2.Z.execute(z2::z);
        }
    }

    public void serverAttribute(EntityAttributeInstance entityAttributeInstance) {
        this.S.Z(entityAttributeInstance);
        this.z.Z(entityAttributeInstance);
    }

    private static final class z {
        final MinecraftServer Z;
        final sn a = new sn();
        final sn M = new sn();
        volatile boolean A = true;

        z(MinecraftServer minecraftServer) {
            this.Z = minecraftServer;
        }

        void z() {
            this.a.release();
            this.M.release();
        }
    }
}

