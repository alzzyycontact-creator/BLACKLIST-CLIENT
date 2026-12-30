package com.blacklist.mixin;

import com.blacklist.module.modules.render.Ui3D;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={GameRenderer.class})
public abstract class Ui3DCameraMixin {
    @Inject(method={"updateCamera"}, at={@At(value="HEAD")})
    private void blacklist$perspective(CallbackInfo callbackInfo) {
        Ui3D.updatePerspective();
    }
}

