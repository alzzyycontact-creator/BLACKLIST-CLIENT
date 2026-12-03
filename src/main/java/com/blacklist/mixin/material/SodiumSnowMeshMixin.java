/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.BlockView
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.block.BlockState
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Coerce
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin.material;

import com.blacklist.material.SodiumTerrain;
import com.blacklist.material.TerrainVertexTags;
import net.minecraft.world.BlockView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets={"net/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/BlockRenderer"}, remap=false)
public abstract class SodiumSnowMeshMixin {
    @Unique
    private BlockView J;

    @Inject(method={"prepare"}, at={@At(value="HEAD")}, require=0, remap=false)
    private void blacklist$snowLevel(@Coerce Object object, @Coerce Object object2, @Coerce Object object3, CallbackInfo callbackInfo) {
        BlockView blockView;
        this.J = object2 instanceof BlockView ? (blockView = (BlockView)object2) : null;
    }

    @Inject(method={"release"}, at={@At(value="HEAD")}, require=0, remap=false)
    private void blacklist$snowRelease(CallbackInfo callbackInfo) {
        this.J = null;
        TerrainVertexTags.endSodiumBlock();
    }

    @Inject(method={"renderModel"}, at={@At(value="HEAD")}, require=0, remap=false)
    private void blacklist$snowBlock(@Coerce Object object, BlockState blockState, BlockPos blockPos, BlockPos blockPos2, CallbackInfo callbackInfo) {
        TerrainVertexTags.beginSodiumBlock(blockState, blockPos2, this.J, blockPos);
    }

    @Inject(method={"renderModel"}, at={@At(value="RETURN")}, require=0, remap=false)
    private void blacklist$snowBlockEnd(@Coerce Object object, BlockState blockState, BlockPos blockPos, BlockPos blockPos2, CallbackInfo callbackInfo) {
        TerrainVertexTags.endSodiumBlock();
    }

    @Inject(method={"bufferQuad"}, at={@At(value="INVOKE", target="Lnet/caffeinemc/mods/sodium/client/render/chunk/vertex/builder/ChunkMeshBufferBuilder;push([Lnet/caffeinemc/mods/sodium/client/render/chunk/vertex/format/ChunkVertexEncoder$Vertex;I)V")}, require=0, remap=false)
    private void blacklist$snowQuad(@Coerce Object object, float[] fArray, @Coerce Object object2, CallbackInfo callbackInfo) {
        SodiumTerrain.tagQuad(this, object2);
    }
}

