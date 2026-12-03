/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Position
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.block.ShapeContext
 *  net.minecraft.world.RaycastContext
 *  net.minecraft.world.RaycastContext$FluidHandling
 *  net.minecraft.world.RaycastContext$ShapeType
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.client.world.ClientWorld
 */
package com.blacklist.render;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Position;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.ShapeContext;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.world.ClientWorld;

public final class ParticleContact {
    public static Hit trace(ClientWorld clientWorld, Vec3d vec3d, Vec3d vec3d2) {
        if (clientWorld == null || vec3d.squaredDistanceTo(vec3d2) > 64.0 || !clientWorld.isChunkLoaded(BlockPos.ofFloored((Position)vec3d)) || !clientWorld.isChunkLoaded(BlockPos.ofFloored((Position)vec3d2))) {
            return null;
        }
        BlockHitResult blockHitResult = clientWorld.raycast(new RaycastContext(vec3d, vec3d2, RaycastContext.ShapeType.field_17558, RaycastContext.FluidHandling.field_1348, ShapeContext.absent()));
        if (blockHitResult.getType() != HitResult.Type.field_1332 || blockHitResult.isInsideBlock()) {
            return null;
        }
        Direction direction = blockHitResult.getSide();
        return new Hit(blockHitResult.getPos(), new Vec3d((double)direction.getOffsetX(), (double)direction.getOffsetY(), (double)direction.getOffsetZ()));
    }

    private ParticleContact() {
    }

    public record Hit(Vec3d point, Vec3d normal) {
    }

    @FunctionalInterface
    public static interface Trace {
        public Hit trace(Vec3d var1, Vec3d var2);
    }
}

