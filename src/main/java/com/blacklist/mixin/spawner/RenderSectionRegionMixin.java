/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.entity.MobSpawnerBlockEntity
 *  net.minecraft.block.BlockState
 *  net.minecraft.client.render.chunk.ChunkRendererRegion
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin.spawner;

import com.blacklist.spawner.SpawnerHooks;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.chunk.ChunkRendererRegion;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ChunkRendererRegion.class})
public abstract class RenderSectionRegionMixin {
    @Shadow
    @Final
    private World world;

    @Inject(method={"getBlockState"}, at={@At(value="RETURN")}, cancellable=true)
    private void fakeLootdrop$replaceTerrainState(BlockPos blockPos, CallbackInfoReturnable<BlockState> callbackInfoReturnable) {
        callbackInfoReturnable.setReturnValue((Object)SpawnerHooks.terrainState(blockPos, (BlockState)callbackInfoReturnable.getReturnValue()));
    }

    @Inject(method={"getBlockEntity"}, at={@At(value="HEAD")}, cancellable=true)
    private void fakeSpawner$regionBlockEntity(BlockPos blockPos, CallbackInfoReturnable<BlockEntity> callbackInfoReturnable) {
        MobSpawnerBlockEntity mobSpawnerBlockEntity = SpawnerHooks.fakeBlockEntity(this.world, blockPos);
        if (mobSpawnerBlockEntity != null) {
            callbackInfoReturnable.setReturnValue((Object)mobSpawnerBlockEntity);
        }
    }
}

