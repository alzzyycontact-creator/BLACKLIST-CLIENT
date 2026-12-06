/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.systems.RenderPass
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.render.LightmapTextureManager
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.WorldColor;
import com.blacklist.module.modules.render.Fullbright;
import com.blacklist.render.WorldLightingTint;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={LightmapTextureManager.class})
public abstract class WorldColorLightmapMixin {
    @Shadow
    private boolean dirty;
    @Unique
    private int d = -1;
    @Unique
    private float P;
    @Unique
    private Object f;

    @Inject(method={"update"}, at={@At(value="HEAD")})
    private void refreshTint(float f, CallbackInfo callbackInfo) {
        WorldColor worldColor = WorldColor.getInstance();
        boolean bl = worldColor != null && worldColor.appliesAmbientTint();
        int n = bl ? (Integer)worldColor.ambient.getValue() : -1;
        float f2 = bl ? ((Double)worldColor.ambientStrength.getValue()).floatValue() : 0.0f;
        ClientWorld clientWorld = MinecraftClient.getInstance().world;
        if (clientWorld != this.f || n != this.d || f2 != this.P) {
            this.dirty = true;
            this.f = clientWorld;
            this.d = n;
            this.P = f2;
        }
        if (this.dirty) {
            WorldLightingTint.prepare(this.d, this.P);
        }
    }

    @WrapOperation(method={"update"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/option/SimpleOption;getValue()Ljava/lang/Object;")})
    private Object blacklist$lightmapGamma(SimpleOption<?> option, Operation<Object> operation) {
        Object original = operation.call(option);
        MinecraftClient client = MinecraftClient.getInstance();
        return client.options != null && option == client.options.getGamma() && Fullbright.boostLightmapGamma()
                ? Double.valueOf(16.0) : original;
    }

    @WrapOperation(method={"update"}, at={@At(value="INVOKE", target="Lcom/mojang/blaze3d/systems/RenderPass;setPipeline(Lcom/mojang/blaze3d/pipeline/RenderPipeline;)V")})
    private void e(RenderPass renderPass, RenderPipeline renderPipeline, Operation<Void> operation) {
        RenderPipeline renderPipeline2 = WorldLightingTint.pipeline(renderPipeline, this.d, this.P);
        operation.call(new Object[]{renderPass, renderPipeline2});
        WorldLightingTint.bind(renderPass, renderPipeline2);
    }
}

