/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.Constant
 *  org.spongepowered.asm.mixin.injection.ModifyConstant
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.player.FastUse;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value={MinecraftClient.class})
public class FastUseMixin {
    @ModifyConstant(method={"doItemUse()V"}, constant={@Constant(intValue=4)}, require=1, allow=1)
    private int X(int n) {
        return FastUse.cooldown(n);
    }
}

