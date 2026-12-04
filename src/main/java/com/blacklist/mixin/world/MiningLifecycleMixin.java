/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.screen.Overlay
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.network.ClientPlayerInteractionManager
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package com.blacklist.mixin.world;

import com.blacklist.world.AutoTunnel;
import com.blacklist.world.NativeMining;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Overlay;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={MinecraftClient.class})
public abstract class MiningLifecycleMixin {
    @WrapOperation(method={"render"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/screen/Screen;shouldPause()Z")})
    private boolean b(Screen screen, Operation<Boolean> operation) {
        return (Boolean)operation.call(new Object[]{screen}) != false && !AutoTunnel.keepsWorldRunning();
    }

    @WrapOperation(method={"render"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/screen/Overlay;pausesGame()Z")})
    private boolean o(Overlay overlay, Operation<Boolean> operation) {
        return (Boolean)operation.call(new Object[]{overlay}) != false && !AutoTunnel.keepsWorldRunning();
    }

    @WrapOperation(method={"handleBlockBreaking"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayerInteractionManager;cancelBlockBreaking()V")})
    private void Q(ClientPlayerInteractionManager clientPlayerInteractionManager, Operation<Void> operation) {
        if (!NativeMining.retainProgress()) {
            NativeMining.noteVanillaStop();
            operation.call(new Object[]{clientPlayerInteractionManager});
        }
    }
}

