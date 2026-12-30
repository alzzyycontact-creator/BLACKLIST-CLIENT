package com.blacklist.loader.features.combat;

import com.blacklist.loader.CrystalRemoval;
import com.blacklist.module.modules.combat.CrystalOptimizer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.world.ClientWorld;

public final class CrystalRemovalRuntime
implements CrystalRemoval {
    public static final CrystalRemovalRuntime A = new CrystalRemovalRuntime();

    public boolean removeHit(PlayerEntity playerEntity, EndCrystalEntity endCrystalEntity, ClientWorld clientWorld) {
        if (!CrystalOptimizer.canBreak((PlayerEntity)playerEntity)) {
            return false;
        }
        clientWorld.removeEntity(endCrystalEntity.getId(), Entity.RemovalReason.KILLED);
        return true;
    }
}

