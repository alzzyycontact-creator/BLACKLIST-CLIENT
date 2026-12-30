package com.blacklist.mixin;

import com.blacklist.module.modules.movement.NoSlowdown;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ClientPlayerEntity.class})
public class ItemSlowdownMixin {
    @Inject(method={"getActiveItemSpeedMultiplier"}, at={@At(value="HEAD")}, cancellable=true)
    private void itemSpeed(CallbackInfoReturnable<Float> callbackInfoReturnable) {
        NoSlowdown noSlowdown = NoSlowdown.getInstance();
        if (noSlowdown != null && noSlowdown.noItemSlowdown()) {
            callbackInfoReturnable.setReturnValue(Float.valueOf(1.0f));
        }
    }
}

