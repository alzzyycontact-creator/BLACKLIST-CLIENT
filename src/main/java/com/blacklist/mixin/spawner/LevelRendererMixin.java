/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  it.unimi.dsi.fastutil.longs.LongOpenHashSet
 *  net.minecraft.client.render.state.WorldRenderState
 *  net.minecraft.client.render.block.entity.state.BlockEntityRenderState
 *  net.minecraft.client.render.block.entity.state.MobSpawnerBlockEntityRenderState
 *  net.minecraft.world.BlockRenderView
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Box
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.entity.MobSpawnerBlockEntity
 *  net.minecraft.client.render.Camera
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.render.WorldRenderer
 *  net.minecraft.client.render.LightmapTextureManager
 *  net.minecraft.client.render.block.entity.BlockEntityRenderManager
 *  net.minecraft.client.render.block.entity.BlockEntityRenderer
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 */
package com.blacklist.mixin.spawner;

import com.blacklist.render.RenderFrameContext;
import com.blacklist.spawner.SpawnerHooks;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Collection;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import net.minecraft.client.render.block.entity.state.MobSpawnerBlockEntityRenderState;
import net.minecraft.world.BlockRenderView;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value={WorldRenderer.class})
public abstract class LevelRendererMixin {
    @Shadow
    private ClientWorld world;
    @Shadow
    @Final
    private BlockEntityRenderManager blockEntityRenderManager;

    @WrapMethod(method={"fillBlockEntityRenderStates"})
    private void d(Camera camera, float f, WorldRenderState worldRenderState, Operation<Void> operation) {
        BlockPos blockPos;
        operation.call(new Object[]{camera, Float.valueOf(f), worldRenderState});
        if (this.world == null || !SpawnerHooks.active()) {
            return;
        }
        Collection<MobSpawnerBlockEntity> collection = SpawnerHooks.fakeBlockEntities((World)this.world);
        if (collection.isEmpty()) {
            return;
        }
        BlockEntityRenderer blockEntityRenderer = this.blockEntityRenderManager.get((BlockEntity)collection.iterator().next());
        if (blockEntityRenderer == null) {
            return;
        }
        Collection<MobSpawnerBlockEntity> collection2 = SpawnerHooks.fakeBlockEntitiesNear((World)this.world, camera.getCameraPos(), blockEntityRenderer.getRenderDistance());
        LongOpenHashSet longOpenHashSet = new LongOpenHashSet();
        worldRenderState.blockEntityRenderStates.removeIf(value2 -> SpawnerHooks.rendersSpawner(value2.pos) && !blockEntityRenderer.rendersOutsideBoundingBox() && !RenderFrameContext.frustum().isVisible(new Box(value2.pos)));
        for (Object object : worldRenderState.blockEntityRenderStates) {
            if (!SpawnerHooks.rendersSpawner(((BlockEntityRenderState)object).pos)) continue;
            longOpenHashSet.add(((BlockEntityRenderState)object).pos.asLong());
        }
        int n = 0;
        for (BlockEntity blockEntity : collection2) {
            BlockEntityRenderer blockEntityRenderer2;
            blockPos = blockEntity.getPos();
            if (blockEntity.isRemoved() || !this.world.isChunkLoaded(blockPos) || !SpawnerHooks.rendersSpawner(blockPos) || (blockEntityRenderer2 = this.blockEntityRenderManager.get(blockEntity)) == null || !blockEntityRenderer2.isInRenderDistance(blockEntity, camera.getCameraPos()) || !blockEntityRenderer2.rendersOutsideBoundingBox() && !RenderFrameContext.frustum().isVisible(new Box(blockPos))) continue;
            if (longOpenHashSet.contains(blockPos.asLong())) {
                ++n;
                continue;
            }
            BlockEntityRenderState blockEntityRenderState = this.blockEntityRenderManager.getRenderState(blockEntity, f, null);
            if (blockEntityRenderState == null) continue;
            worldRenderState.blockEntityRenderStates.add(blockEntityRenderState);
            ++n;
        }
        SpawnerHooks.recordRenderWork(collection2.size(), n);
        for (BlockEntityRenderState blockEntityRenderState2 : worldRenderState.blockEntityRenderStates) {
            if (!(blockEntityRenderState2 instanceof MobSpawnerBlockEntityRenderState)) continue;
            MobSpawnerBlockEntityRenderState spawnerState = (MobSpawnerBlockEntityRenderState)blockEntityRenderState2;
            if (spawnerState.displayEntityRenderState == null || !SpawnerHooks.rendersSpawner(blockEntityRenderState2.pos)) continue;
            int n2 = LightmapTextureManager.getBlockLightCoordinates((int)blockEntityRenderState2.lightmapCoordinates);
            int n3 = LightmapTextureManager.getSkyLightCoordinates((int)blockEntityRenderState2.lightmapCoordinates);
            for (Direction direction : Direction.values()) {
                BlockPos blockPos2 = blockEntityRenderState2.pos.offset(direction);
                if (!this.world.isChunkLoaded(blockPos2)) continue;
                int n4 = WorldRenderer.getLightmapCoordinates((BlockRenderView)this.world, (BlockPos)blockPos2);
                n2 = Math.max(n2, LightmapTextureManager.getBlockLightCoordinates((int)n4));
                n3 = Math.max(n3, LightmapTextureManager.getSkyLightCoordinates((int)n4));
            }
            spawnerState.displayEntityRenderState.light = blockEntityRenderState2.lightmapCoordinates = LightmapTextureManager.pack((int)n2, (int)n3);
        }
    }
}

