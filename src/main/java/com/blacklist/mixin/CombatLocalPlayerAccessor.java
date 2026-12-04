/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.client.network.ClientPlayerEntity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package com.blacklist.mixin;

import net.minecraft.util.PlayerInput;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={ClientPlayerEntity.class})
public interface CombatLocalPlayerAccessor {
    @Accessor(value="lastPlayerInput")
    public PlayerInput blacklistLastSentInput();

    @Accessor(value="lastSprinting")
    public boolean blacklistWasSprinting();

    @Accessor(value="lastYawClient")
    public float blacklistYRotLast();

    @Accessor(value="lastPitchClient")
    public float blacklistXRotLast();

    @Accessor(value="lastXClient")
    public double blacklistXLast();

    @Accessor(value="lastYClient")
    public double blacklistYLast();

    @Accessor(value="lastZClient")
    public double blacklistZLast();
}

