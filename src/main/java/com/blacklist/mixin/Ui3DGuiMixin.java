package com.blacklist.mixin;

import com.blacklist.module.modules.render.Ui3D;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={InGameHud.class})
public abstract class Ui3DGuiMixin {
    @Inject(method={"render"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklist$hideHud(CallbackInfo callbackInfo) {
        if (Ui3D.hidesHud()) {
            callbackInfo.cancel();
        }
    }
}

