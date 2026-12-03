/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.World
 *  net.minecraft.block.Blocks
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.block.BlockState
 *  net.minecraft.world.chunk.WorldChunk
 *  net.minecraft.client.world.ClientWorld
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package com.blacklist.mixin.spawner;

import com.blacklist.spawner.SpawnerHooks;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={WorldChunk.class})
public abstract class LevelChunkMixin {
    @Shadow
    @Final
    private World world;

    @Redirect(method={"createBlockEntity", "loadBlockEntity", "setBlockEntity"}, at={@At(value="INVOKE", target="Lnet/minecraft/world/chunk/WorldChunk;getBlockState(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/BlockState;")})
    private BlockState fakeSpawner$blockEntityStorageState(WorldChunk worldChunk, BlockPos blockPos) {
        if (!(this.world instanceof ClientWorld) || !SpawnerHooks.rendersSpawner(blockPos)) {
            return worldChunk.getBlockState(blockPos);
        }
        int n = worldChunk.getSectionIndex(blockPos.getY());
        if (n < 0 || n >= worldChunk.getSectionArray().length) {
            return Blocks.field_10124.getDefaultState();
        }
        return worldChunk.getSection(n).getBlockState(blockPos.getX() & 0xF, blockPos.getY() & 0xF, blockPos.getZ() & 0xF);
    }
}

