/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.entity.player.PlayerInventory
 *  net.minecraft.client.Mouse
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package com.blacklist.mixin.rig;

import com.blacklist.rig.RigHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={Mouse.class})
public class MouseMixin {
    @WrapOperation(method={"onMouseScroll"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/player/PlayerInventory;getSelectedSlot()I")})
    private int N(PlayerInventory playerInventory, Operation<Integer> operation) {
        Integer n = RigHooks.hotbarSelection();
        return n == null ? (Integer)operation.call(new Object[]{playerInventory}) : n;
    }
}

