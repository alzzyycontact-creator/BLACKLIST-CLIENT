package com.blacklist.mixin;
import com.blacklist.module.modules.render.Glass;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(WorldRenderer.class)
public abstract class GlassWorldMixin {
    @Inject(method="render",at=@At("HEAD"))
    private void blacklist$beginGlass(CallbackInfo ci){ com.blacklist.render.VisualRuntime.stage("Glass body prepare", Glass::beginWorldPass); }
    @Inject(method="render",at=@At("TAIL"))
    private void blacklist$endGlass(CallbackInfo ci){ Glass.endWorldPass(); }
}
