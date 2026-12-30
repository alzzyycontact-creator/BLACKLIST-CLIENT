package com.blacklist.mixin.rig;

import com.blacklist.rig.RigHooks;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ClientPlayerEntity.class})
public class ArrowLocalPlayerMixin {
    @Inject(method={"closeHandledScreen"}, at={@At(value="HEAD")})
    private void arrow$cursor(CallbackInfo callbackInfo) {
        RigHooks.closeCursor();
    }
}

