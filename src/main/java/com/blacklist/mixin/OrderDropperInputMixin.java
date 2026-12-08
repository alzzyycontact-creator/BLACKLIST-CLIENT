/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.client.input.KeyboardInput
 *  net.minecraft.client.input.Input
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.world.TunnelMotion;
import com.blacklist.module.modules.finding.OrderDropper;
import net.minecraft.util.PlayerInput;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.input.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={KeyboardInput.class})
public abstract class OrderDropperInputMixin
extends Input {
    @Inject(method={"tick"}, at={@At(value="TAIL")})
    private void blacklist$orderDropperInput(CallbackInfo callbackInfo) {
        PlayerInput playerInput = OrderDropper.steeringKeys();
        if (playerInput == null) {
            return;
        }
        this.playerInput = playerInput;
        this.movementVector = TunnelMotion.vector(playerInput);
    }
}

