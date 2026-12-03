/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gl.ShaderLoader
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.EchoHand;
import com.blacklist.module.modules.render.FlameHands;
import com.blacklist.module.modules.render.SwordModels;
import com.blacklist.render.PostEffects;
import net.minecraft.client.gl.ShaderLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ShaderLoader.class})
public class ShaderReloadMixin {
    @Inject(method={"method_62945(Lnet/minecraft/client/gl/ShaderLoader$Definitions;Lnet/minecraft/resource/ResourceManager;Lnet/minecraft/util/profiler/Profiler;)V"}, at={@At(value="TAIL")})
    private void blacklistReload(CallbackInfo callbackInfo) {
        PostEffects.reload();
        FlameHands.clearHands();
        EchoHand.closeHands();
        SwordModels.reloadResources();
    }
}

