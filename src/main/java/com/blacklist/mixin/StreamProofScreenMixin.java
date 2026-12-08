/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.render.GameRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package com.blacklist.mixin;

import com.blacklist.render.streamproof.StreamProofRuntime;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={GameRenderer.class})
public abstract class StreamProofScreenMixin {
    @WrapOperation(method={"render"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/screen/Screen;renderWithTooltip(Lnet/minecraft/client/gui/DrawContext;IIF)V")})
    private void q(Screen screen, DrawContext drawContext, int n, int n2, float f, Operation<Void> operation) {
        if (StreamProofRuntime.hideClientScreen(screen)) {
            operation.call(new Object[]{screen, StreamProofRuntime.interfaceGui(), n, n2, Float.valueOf(f)});
            return;
        }
        operation.call(new Object[]{screen, drawContext, n, n2, Float.valueOf(f)});
        if (StreamProofRuntime.copiesVanillaScreens()) {
            operation.call(new Object[]{screen, StreamProofRuntime.interfaceGui(), n, n2, Float.valueOf(f)});
        }
    }
}

