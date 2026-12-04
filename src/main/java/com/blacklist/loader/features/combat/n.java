/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.CriticalJump
 */
package com.blacklist.loader.features.combat;

import com.blacklist.loader.CriticalJump;
import net.minecraft.client.network.ClientPlayerEntity;

public final class n
implements CriticalJump {
    public static final CriticalJump G = new n();

    public boolean steady(ClientPlayerEntity clientPlayerEntity) {
        return !clientPlayerEntity.isTouchingWater() && !clientPlayerEntity.isInLava() && !clientPlayerEntity.isClimbing() && !clientPlayerEntity.hasVehicle() && !clientPlayerEntity.isSprinting() && !clientPlayerEntity.getAbilities().flying && !clientPlayerEntity.isGliding() && !clientPlayerEntity.hasBlindnessEffect() && !clientPlayerEntity.isUsingItem();
    }

    public boolean rising(ClientPlayerEntity clientPlayerEntity) {
        return !clientPlayerEntity.isOnGround() && clientPlayerEntity.getVelocity().y > 0.0 && clientPlayerEntity.getAttackCooldownProgress(0.0f) >= 1.0f;
    }

    public boolean jump(ClientPlayerEntity clientPlayerEntity, boolean bl) {
        if (!clientPlayerEntity.isOnGround() || clientPlayerEntity.getVelocity().y > 0.0 || clientPlayerEntity.getAttackCooldownProgress(0.0f) < 1.0f) {
            return false;
        }
        if (!bl) {
            clientPlayerEntity.jump();
        } else {
            clientPlayerEntity.setVelocity(clientPlayerEntity.getVelocity().x, 0.1, clientPlayerEntity.getVelocity().z);
        }
        return true;
    }

    public boolean falling(ClientPlayerEntity clientPlayerEntity) {
        return !clientPlayerEntity.isOnGround() && clientPlayerEntity.fallDistance > 0.0 && clientPlayerEntity.getVelocity().y < 0.0 && clientPlayerEntity.getAttackCooldownProgress(0.0f) >= 1.0f;
    }
}

