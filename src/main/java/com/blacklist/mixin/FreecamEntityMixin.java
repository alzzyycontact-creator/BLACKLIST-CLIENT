package com.blacklist.mixin;

import com.blacklist.control.CameraState;
import com.blacklist.module.modules.player.Freecam;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={Entity.class})
public abstract class FreecamEntityMixin {
    @Inject(method={"isInvisibleTo"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistFreecamBody(PlayerEntity playerEntity, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (CameraState.free() && Freecam.showBody() && (Object)this == MinecraftClient.getInstance().player && playerEntity == (Object)this) {
            callbackInfoReturnable.setReturnValue(false);
        }
    }
}

