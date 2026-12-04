/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CombatPortSupport
 *  com.blacklist.loader.ShieldSwap
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.combat;

import com.blacklist.control.CombatPortSupport;
import com.blacklist.loader.ShieldSwap;
import com.blacklist.render.BlacklistLog;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public final class sk
implements ShieldSwap {
    private PlayerEntity K;
    private int Z;

    public boolean blocks(ClientPlayerEntity clientPlayerEntity, PlayerEntity playerEntity) {
        return CombatPortSupport.shieldBlocks((LivingEntity)playerEntity, (ClientPlayerEntity)clientPlayerEntity) && !CombatPortSupport.shieldBroken((LivingEntity)playerEntity);
    }

    public int axe(ClientPlayerEntity clientPlayerEntity) {
        return CombatPortSupport.shieldBreakerSlot((ClientPlayerEntity)clientPlayerEntity);
    }

    public void hit(PlayerEntity playerEntity) {
        CombatPortSupport.noteShieldBroken((LivingEntity)playerEntity);
        this.K = playerEntity;
        this.Z = playerEntity.age;
    }

    public boolean retry(ClientWorld clientWorld) {
        PlayerEntity playerEntity = this.K;
        if (playerEntity == null) {
            return false;
        }
        int n2 = playerEntity.age - this.Z;
        if (playerEntity.isRemoved() || playerEntity.getEntityWorld() != clientWorld) {
            this.K = null;
        } else if (!playerEntity.isUsingItem()) {
            this.K = null;
            BlacklistLog.debug((String)"ShieldBreaker", (String)"Shield of {} went down {} ticks after the axe hit", (Object[])new Object[]{playerEntity.getId(), n2});
        } else if (!CombatPortSupport.shieldBroken((LivingEntity)playerEntity)) {
            this.K = null;
            BlacklistLog.info((String)"ShieldBreaker", (String)"Shield of {} still up {} ticks after the axe hit; the next hit retries", (Object[])new Object[]{playerEntity.getId(), n2});
            return true;
        }
        return false;
    }

    public void clear() {
        this.K = null;
    }
}

