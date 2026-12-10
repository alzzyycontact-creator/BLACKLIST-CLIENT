/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.block.BlockState
 *  net.minecraft.client.world.WorldEventHandler
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package com.blacklist.mixin.spawner;

import com.blacklist.spawner.SpawnerHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.WorldEventHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={WorldEventHandler.class})
public abstract class LevelEventHandlerMixin {
    @WrapOperation(method={"processWorldEvent"}, at={@At(value="INVOKE", target="Lnet/minecraft/block/Block;getStateFromRawId(I)Lnet/minecraft/block/BlockState;", ordinal=0)})
    private BlockState X(int n, Operation<BlockState> operation, int n2, BlockPos blockPos, int n3) {
        return SpawnerHooks.worldState(blockPos, (BlockState)operation.call(new Object[]{n}));
    }
}

