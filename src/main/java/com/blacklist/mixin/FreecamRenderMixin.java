/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyExpressionValue
 *  net.minecraft.client.render.GameRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package com.blacklist.mixin;

import com.blacklist.control.CameraState;
import com.blacklist.module.modules.player.Freecam;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={GameRenderer.class})
public abstract class FreecamRenderMixin {
    @ModifyExpressionValue(method={"renderHand"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/option/Perspective;isFirstPerson()Z")})
    private boolean v(boolean bl) {
        return CameraState.free() ? Freecam.showHands() : bl;
    }
}

