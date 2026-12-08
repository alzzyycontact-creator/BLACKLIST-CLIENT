/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package com.blacklist.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={MinecraftClient.class})
public interface CombatMinecraftAccessor {
    @Accessor(value="attackCooldown")
    public int blacklistAttackDelay();

    @Accessor(value="attackCooldown")
    public void blacklistAttackDelay(int var1);

    @Accessor(value="itemUseCooldown")
    public int blacklistUseDelay();

    @Accessor(value="itemUseCooldown")
    public void blacklistUseDelay(int var1);
}

