/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

import com.blacklist.loader.features.combat.sw;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;

public final class sb {
    public static final double V = 5.0;

    public static float G(LivingEntity livingEntity, BlockPos blockPos, BlockPos blockPos2) {
        if (livingEntity instanceof PlayerEntity) {
            PlayerEntity playerEntity = (PlayerEntity)livingEntity;
            if (playerEntity.getAbilities().invulnerable) {
                return 0.0f;
            }
        }
        return sb.A(livingEntity, blockPos, sb.P(livingEntity, blockPos, blockPos2));
    }

    public static float A(LivingEntity livingEntity, BlockPos blockPos, float f2) {
        double d2;
        if (livingEntity instanceof PlayerEntity) {
            PlayerEntity playerEntity = (PlayerEntity)livingEntity;
            if (playerEntity.getAbilities().invulnerable) {
                return 0.0f;
            }
        }
        if ((d2 = livingEntity.getEntityPos().distanceTo(Vec3d.ofCenter(blockPos))) > 10.0) {
            return 0.0f;
        }
        return sw.g(livingEntity, sw.W(d2, f2, 5.0));
    }

    public static float P(LivingEntity livingEntity, BlockPos blockPos, BlockPos blockPos2) {
        Vec3d vec3d3 = Vec3d.ofCenter(blockPos);
        if (livingEntity.getEntityPos().distanceTo(vec3d3) > 10.0) {
            return 0.0f;
        }
        World world = livingEntity.getEntityWorld();
        return sb.r(vec3d3, livingEntity.getBoundingBox(), blockPos, blockPos2, (vec3d, vec3d2) -> world.raycast(new RaycastContext((Vec3d)vec3d, (Vec3d)vec3d2, RaycastContext$ShapeType.field_17558, RaycastContext$FluidHandling.field_1348, livingEntity)));
    }

    public static List<BlockPos> x(BlockPos blockPos, Vec3d vec3d) {
        Vec3d vec3d2 = vec3d.subtract(Vec3d.ofCenter(blockPos));
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>(26);
        for (int i2 = -1; i2 <= 1; ++i2) {
            for (int i3 = -1; i3 <= 1; ++i3) {
                for (int i4 = -1; i4 <= 1; ++i4) {
                    if (i2 == 0 && i3 == 0 && i4 == 0 || !((double)i2 * vec3d2.x + (double)i3 * vec3d2.y + (double)i4 * vec3d2.z > 0.0)) continue;
                    arrayList.add(blockPos.method_10069(i2, i3, i4));
                }
            }
        }
        return arrayList;
    }

    public static float r(Vec3d vec3d, Box box, BlockPos blockPos, BlockPos blockPos2, BiFunction<Vec3d, Vec3d, BlockHitResult> biFunction) {
        double d2 = 1.0 / ((box.maxX - box.minX) * 2.0 + 1.0);
        double d3 = 1.0 / ((box.maxY - box.minY) * 2.0 + 1.0);
        double d4 = 1.0 / ((box.maxZ - box.minZ) * 2.0 + 1.0);
        if (d2 < 0.0 || d3 < 0.0 || d4 < 0.0) {
            return 0.0f;
        }
        double d5 = (1.0 - Math.floor(1.0 / d2) * d2) / 2.0;
        double d6 = (1.0 - Math.floor(1.0 / d4) * d4) / 2.0;
        Box box2 = blockPos2 == null ? null : new Box(blockPos2);
        int n2 = 0;
        int n3 = 0;
        for (double d7 = 0.0; d7 <= 1.0; d7 += d2) {
            for (double d8 = 0.0; d8 <= 1.0; d8 += d3) {
                for (double d9 = 0.0; d9 <= 1.0; d9 += d4) {
                    boolean bl;
                    Vec3d vec3d2 = new Vec3d(MathHelper.lerp(d7, box.minX, box.maxX) + d5, MathHelper.lerp(d8, box.minY, box.maxY), MathHelper.lerp(d9, box.minZ, box.maxZ) + d6);
                    BlockHitResult blockHitResult = biFunction.apply(vec3d2, vec3d);
                    boolean bl2 = bl = blockHitResult.getType() == HitResult$Type.field_1333;
                    if ((bl || blockHitResult.getBlockPos().equals(blockPos)) && (box2 == null || !box2.contains(vec3d2) && box2.raycast(vec3d2, bl ? vec3d : blockHitResult.getPos()).isEmpty())) {
                        ++n2;
                    }
                    ++n3;
                }
            }
        }
        return (float)n2 / (float)n3;
    }

    private sb() {
    }
}

