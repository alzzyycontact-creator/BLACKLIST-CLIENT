/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.block.BlockState
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Desc
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin.spawner.compat.sodium;

import com.blacklist.spawner.SpawnerHooks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets={"net/caffeinemc/mods/sodium/client/world/LevelSlice"}, remap=false)
public abstract class SodiumLevelSliceMixin {
    @Inject(target={@Desc(args={int.class, int.class, int.class}, ret=BlockState.class, value="getBlockState")}, at={@At(value="RETURN")}, cancellable=true, remap=false)
    private void fakeLootdrop$replaceTerrainState(int n, int n2, int n3, CallbackInfoReturnable<BlockState> callbackInfoReturnable) {
        callbackInfoReturnable.setReturnValue((Object)SpawnerHooks.terrainState(BlockPos.asLong((int)n, (int)n2, (int)n3), (BlockState)callbackInfoReturnable.getReturnValue()));
    }
}

