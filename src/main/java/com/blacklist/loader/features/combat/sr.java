/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.CrystalRemoval
 *  com.blacklist.module.modules.combat.CrystalOptimizer
 */
package com.blacklist.loader.features.combat;

import com.blacklist.loader.CrystalRemoval;
import com.blacklist.module.modules.combat.CrystalOptimizer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.world.ClientWorld;

public final class sr
implements CrystalRemoval {
    public static final sr A = new sr();

    public boolean removeHit(PlayerEntity playerEntity, EndCrystalEntity endCrystalEntity, ClientWorld clientWorld) {
        if (!CrystalOptimizer.canBreak((PlayerEntity)playerEntity)) {
            return false;
        }
        clientWorld.removeEntity(endCrystalEntity.getId(), Entity$RemovalReason.KILLED);
        return true;
    }
}

