package com.blacklist.mixin.rig;

import com.blacklist.rig.RigHooks;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ClientPlayerEntity.class})
public class FiftyPlayerInputMixin {
    @Inject(method={"dropSelectedItem"}, at={@At(value="HEAD")}, cancellable=true)
    private void fifty$protectHeld(boolean bl, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (RigHooks.blocksDrop()) {
            callbackInfoReturnable.setReturnValue(false);
        }
    }
}

