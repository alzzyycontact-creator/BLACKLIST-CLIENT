/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.input.KeyboardInput
 *  net.minecraft.client.input.Input
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.control.CameraState;
import com.blacklist.module.modules.player.Freecam;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.input.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={KeyboardInput.class})
public abstract class CameraInputMixin
extends Input {
    @Inject(method={"tick"}, at={@At(value="TAIL")})
    private void consumeCameraInput(CallbackInfo callbackInfo) {
        if (CameraState.free()) {
            this.playerInput = Freecam.bodyInput(this.playerInput);
            this.movementVector = Freecam.bodyMoveVector(this.playerInput);
        }
    }
}

