/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyExpressionValue
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.option.CloudRenderMode
 *  net.minecraft.client.render.ChunkBuilderMode
 *  net.minecraft.client.option.SimpleOption
 *  net.minecraft.client.render.WorldRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.player.Performance;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.render.ChunkBuilderMode;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={WorldRenderer.class})
public abstract class PerformanceOptionsMixin {
    @WrapOperation(method={"updateChunks"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/option/SimpleOption;getValue()Ljava/lang/Object;")})
    private Object N(SimpleOption<?> simpleOption, Operation<Object> operation) {
        Object object = operation.call(new Object[]{simpleOption});
        return simpleOption == MinecraftClient.getInstance().options.getChunkBuilderMode() ? Performance.chunkPriority((ChunkBuilderMode)object) : object;
    }

    @ModifyExpressionValue(method={"render"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/option/GameOptions;getCloudRenderModeValue()Lnet/minecraft/client/option/CloudRenderMode;")})
    private CloudRenderMode K(CloudRenderMode cloudRenderMode) {
        return Performance.cloudStatus(cloudRenderMode);
    }
}

