package com.blacklist.mixin.world;

import com.blacklist.world.AutoTunnel;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={GameRenderer.class})
public abstract class TunnelFocusMixin {
    @WrapOperation(method={"render"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/MinecraftClient;openGameMenu(Z)V")})
    private void O(MinecraftClient minecraftClient, boolean bl, Operation<Void> operation) {
        if (!AutoTunnel.keepsWorldRunning()) {
            operation.call(new Object[]{minecraftClient, bl});
        }
    }
}

