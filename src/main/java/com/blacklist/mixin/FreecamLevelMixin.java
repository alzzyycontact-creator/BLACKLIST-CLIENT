/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.render.Camera
 *  net.minecraft.client.render.Frustum
 *  net.minecraft.client.render.WorldRenderer
 *  net.minecraft.client.render.entity.EntityRenderManager
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package com.blacklist.mixin;

import com.blacklist.control.CameraState;
import com.blacklist.module.modules.player.Freecam;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.EntityRenderManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={WorldRenderer.class})
public abstract class FreecamLevelMixin {
    @Unique
    private boolean R;

    @WrapOperation(method={"fillEntityRenderStates"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/entity/EntityRenderManager;shouldRender(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/render/Frustum;DDD)Z")})
    private boolean j(EntityRenderManager entityRenderManager, Entity entity, Frustum frustum, double d, double d2, double d3, Operation<Boolean> operation) {
        return (!CameraState.free() || Freecam.showBody() || entity != MinecraftClient.getInstance().player) && (Boolean)operation.call(new Object[]{entityRenderManager, entity, frustum, d, d2, d3}) != false;
    }

    @Redirect(method={"fillEntityRenderStates"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/WorldRenderer;isRenderingReady(Lnet/minecraft/util/math/BlockPos;)Z")})
    private boolean blacklistFreecamEntitySection(WorldRenderer worldRenderer, BlockPos blockPos) {
        return CameraState.free() || worldRenderer.isRenderingReady(blockPos);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @WrapOperation(method={"render"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/WorldRenderer;updateCamera(Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/Frustum;Z)V")})
    private void W(WorldRenderer worldRenderer, Camera camera, Frustum frustum, boolean bl, Operation<Void> operation) {
        boolean bl2 = CameraState.free();
        if (bl2 != this.R) {
            worldRenderer.scheduleTerrainUpdate();
        }
        this.R = bl2;
        if (!bl2) {
            operation.call(new Object[]{worldRenderer, camera, frustum, bl});
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        boolean bl3 = minecraftClient.chunkCullingEnabled;
        try {
            minecraftClient.chunkCullingEnabled = false;
            operation.call(new Object[]{worldRenderer, camera, frustum, bl});
        }
        finally {
            minecraftClient.chunkCullingEnabled = bl3;
        }
    }
}

