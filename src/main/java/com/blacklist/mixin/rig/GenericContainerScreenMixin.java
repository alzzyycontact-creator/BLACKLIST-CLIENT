package com.blacklist.mixin.rig;

import com.blacklist.rig.RigHooks;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={HandledScreen.class})
public abstract class GenericContainerScreenMixin {
    @Shadow
    @Final
    protected ScreenHandler handler;

    @Inject(method={"init"}, at={@At(value="TAIL")})
    private void blacklistRig$initializeRigContainer(CallbackInfo callbackInfo) {
        RigHooks.containerInit(this.handler);
    }
}

