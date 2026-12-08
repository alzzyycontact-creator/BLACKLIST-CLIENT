/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.LivingEntity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package com.blacklist.mixin;

import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={LivingEntity.class})
public interface CombatLivingEntityAccessor {
    @Accessor(value="ticksSinceLastAttack")
    public int blacklistAttackStrengthTicker();

    @Accessor(value="ticksSinceLastAttack")
    public void blacklistAttackStrengthTicker(int var1);

    @Accessor(value="jumpingCooldown")
    public int blacklistNoJumpDelay();
}

