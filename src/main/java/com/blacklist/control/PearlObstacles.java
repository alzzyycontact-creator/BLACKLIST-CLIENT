/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.projectile.ProjectileEntity
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Position
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.registry.tag.FluidTags
 *  net.minecraft.world.RaycastContext
 *  net.minecraft.world.RaycastContext$FluidHandling
 *  net.minecraft.world.RaycastContext$ShapeType
 *  net.minecraft.util.hit.BlockHitResult
 */
package com.blacklist.control;

import com.blacklist.control.PearlIntercept;
import java.util.Optional;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Position;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;

public final class PearlObstacles
implements PearlIntercept.World {
    private final World P;
    private final Entity z;

    public PearlObstacles(World world, Entity entity) {
        this.P = world;
        this.z = entity;
    }

    @Override
    public double clip(Vec3d vec3d, Vec3d vec3d2) {
        double d = vec3d.distanceTo(vec3d2);
        if (d < 1.0E-7) {
            return 1.0;
        }
        BlockHitResult blockHitResult = this.P.raycast(new RaycastContext(vec3d, vec3d2, RaycastContext$ShapeType.field_17558, RaycastContext$FluidHandling.field_1348, this.z));
        double d2 = blockHitResult.getType() == HitResult$Type.field_1333 ? 1.0 : vec3d.distanceTo(blockHitResult.getPos()) / d;
        for (Entity entity2 : this.P.getOtherEntities(this.z, new Box(vec3d, vec3d2).expand(1.0), entity -> entity.canBeHitByProjectile() && !(entity instanceof ProjectileEntity) && !entity.isSpectator())) {
            Optional optional = entity2.getBoundingBox().expand(0.3).raycast(vec3d, vec3d2);
            if (!optional.isPresent()) continue;
            d2 = Math.min(d2, vec3d.distanceTo((Vec3d)optional.get()) / d);
        }
        return d2;
    }

    @Override
    public boolean water(Vec3d vec3d) {
        return this.P.getFluidState(BlockPos.ofFloored((Position)vec3d)).isIn(FluidTags.field_15517);
    }
}

