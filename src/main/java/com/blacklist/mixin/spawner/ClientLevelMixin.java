/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.block.Blocks
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.block.BlockState
 *  net.minecraft.world.chunk.WorldChunk
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.sound.SoundEvent
 *  net.minecraft.sound.SoundCategory
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.registry.entry.RegistryEntry
 *  net.minecraft.registry.Registries
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin.spawner;

import com.blacklist.spawner.PileSound;
import com.blacklist.spawner.SpawnerHooks;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundCategory;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.Registries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ClientWorld.class})
public abstract class ClientLevelMixin {
    @Inject(method={"setBlockState"}, at={@At(value="RETURN")})
    private void fakeSpawner$predictPlacement(BlockPos blockPos, BlockState blockState, int n, int n2, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (((Boolean)callbackInfoReturnable.getReturnValue()).booleanValue() && SpawnerHooks.active()) {
            SpawnerHooks.predictPlacement(blockPos, blockState);
        }
    }

    @Inject(method={"processPendingUpdate"}, at={@At(value="HEAD")})
    private void fakeSpawner$reconcilePrediction(BlockPos blockPos, BlockState blockState, Vec3d vec3d, CallbackInfo callbackInfo) {
        if (SpawnerHooks.active()) {
            SpawnerHooks.trackWorldState(blockPos, blockState);
        }
    }

    @Redirect(method={"setBlockState", "processPendingUpdate"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/world/ClientWorld;getBlockState(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/BlockState;")})
    private BlockState fakeSpawner$rawPredictionState(ClientWorld clientWorld, BlockPos blockPos) {
        if (!SpawnerHooks.active()) {
            return clientWorld.getBlockState(blockPos);
        }
        if (clientWorld.isOutOfHeightLimit(blockPos)) {
            return Blocks.field_10124.getDefaultState();
        }
        WorldChunk worldChunk = clientWorld.getWorldChunk(blockPos);
        return worldChunk.getSection(worldChunk.getSectionIndex(blockPos.getY())).getBlockState(blockPos.getX() & 0xF, blockPos.getY() & 0xF, blockPos.getZ() & 0xF);
    }

    @Inject(method={"handleBlockUpdate"}, at={@At(value="HEAD")})
    private void fakeSpawner$trackServerState(BlockPos blockPos, BlockState blockState, int n, CallbackInfo callbackInfo) {
        if (!SpawnerHooks.active()) {
            return;
        }
        SpawnerHooks.trackWorldState(blockPos, blockState);
    }

    @ModifyVariable(method={"addBlockBreakParticles"}, at={@At(value="HEAD")}, argsOnly=true, ordinal=0)
    private BlockState fakeLootdrop$replaceDestroyParticleState(BlockState blockState, BlockPos blockPos, BlockState blockState2) {
        return SpawnerHooks.worldState(blockPos, blockState);
    }

    @Redirect(method={"spawnBlockBreakingParticle"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/world/ClientWorld;getBlockState(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/BlockState;")})
    private BlockState fakeLootdrop$replaceHitParticleState(ClientWorld clientWorld, BlockPos blockPos) {
        return SpawnerHooks.worldState(blockPos, clientWorld.getBlockState(blockPos));
    }

    @Inject(method={"playSound(Lnet/minecraft/entity/Entity;DDDLnet/minecraft/registry/entry/RegistryEntry;Lnet/minecraft/sound/SoundCategory;FFJ)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void fakeSpawner$playSeededSound(Entity entity, double d, double d2, double d3, RegistryEntry<SoundEvent> registryEntry, SoundCategory soundCategory, float f, float f2, long l, CallbackInfo callbackInfo) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!minecraftClient.isOnThread() || soundCategory != SoundCategory.field_15245) {
            return;
        }
        PileSound pileSound = SpawnerHooks.pileSound(BlockPos.ofFloored((double)d, (double)d2, (double)d3), (SoundEvent)registryEntry.comp_349(), f, f2);
        if (pileSound == null) {
            return;
        }
        callbackInfo.cancel();
        ((ClientWorld)this).playSound(entity, d, d2, d3, Registries.SOUND_EVENT.getEntry((Object)pileSound.event()), soundCategory, pileSound.volume(), pileSound.pitch(), l);
    }
}

