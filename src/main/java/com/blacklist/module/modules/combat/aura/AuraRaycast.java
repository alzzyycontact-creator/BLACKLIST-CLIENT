/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.effect.StatusEffects
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.projectile.ProjectileUtil
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.consume.UseAction
 *  net.minecraft.block.Blocks
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.world.RaycastContext
 *  net.minecraft.world.RaycastContext$FluidHandling
 *  net.minecraft.world.RaycastContext$ShapeType
 *  net.minecraft.util.hit.EntityHitResult
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.component.DataComponentTypes
 */
package com.blacklist.module.modules.combat.aura;

import com.blacklist.module.modules.combat.aura.RotationMath;
import java.util.Optional;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.item.consume.UseAction;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;

public final class AuraRaycast {
    private AuraRaycast() {
    }

    public static double distance(ClientPlayerEntity clientPlayerEntity, Box box) {
        Vec3d vec3d = clientPlayerEntity.getEyePos();
        Vec3d vec3d2 = new Vec3d(MathHelper.clamp((double)vec3d.x, (double)box.minX, (double)box.maxX), MathHelper.clamp((double)vec3d.y, (double)box.minY, (double)box.maxY), MathHelper.clamp((double)vec3d.z, (double)box.minZ, (double)box.maxZ));
        return vec3d2.subtract(vec3d).length();
    }

    public static boolean canCrit(ClientPlayerEntity clientPlayerEntity) {
        if (clientPlayerEntity == null || clientPlayerEntity.getEntityWorld() == null) {
            return false;
        }
        return !clientPlayerEntity.hasStatusEffect(StatusEffects.field_5902) && !clientPlayerEntity.hasStatusEffect(StatusEffects.field_5919) && !clientPlayerEntity.isTouchingWater() && !clientPlayerEntity.isInLava() && !clientPlayerEntity.getAbilities().flying && !clientPlayerEntity.isGliding() && !clientPlayerEntity.isClimbing() && !clientPlayerEntity.hasVehicle();
    }

    public static boolean critReady(ClientPlayerEntity clientPlayerEntity) {
        if (!AuraRaycast.canCrit(clientPlayerEntity)) {
            return false;
        }
        if (AuraRaycast.inWeb()) {
            return !clientPlayerEntity.isOnGround();
        }
        return clientPlayerEntity.fallDistance > 0.0 && !clientPlayerEntity.isOnGround();
    }

    public static boolean hits(ClientPlayerEntity clientPlayerEntity, Box box, float f, float f2, double d, boolean bl) {
        Vec3d vec3d;
        Vec3d vec3d2 = clientPlayerEntity.getEyePos();
        Vec3d vec3d3 = RotationMath.direction(f, f2);
        Vec3d vec3d4 = vec3d2.add(vec3d3.multiply(d + 1.0));
        double d2 = d;
        if (!bl && (vec3d = clientPlayerEntity.getEntityWorld().raycast(new RaycastContext(vec3d2, vec3d4, RaycastContext$ShapeType.field_17558, RaycastContext$FluidHandling.field_1348, (Entity)clientPlayerEntity))).getType() != HitResult$Type.field_1333) {
            d2 = vec3d2.distanceTo(vec3d.getPos());
        }
        return box.raycast(vec3d2, vec3d = vec3d2.add(vec3d3.multiply(d2))).isPresent() || box.contains(vec3d2);
    }

    public static EntityHitResult entity(ClientPlayerEntity clientPlayerEntity, float f, float f2, double d, boolean bl) {
        Box box;
        if (clientPlayerEntity == null || clientPlayerEntity.getEntityWorld() == null || d <= 0.0) {
            return null;
        }
        Vec3d vec3d = clientPlayerEntity.getEyePos();
        Vec3d vec3d2 = RotationMath.direction(f, f2);
        Vec3d vec3d3 = vec3d.add(vec3d2.multiply(d));
        double d2 = d * d;
        if (!bl && (box = clientPlayerEntity.getEntityWorld().raycast(new RaycastContext(vec3d, vec3d3, RaycastContext$ShapeType.field_17558, RaycastContext$FluidHandling.field_1348, (Entity)clientPlayerEntity))).getType() != HitResult$Type.field_1333) {
            d2 = vec3d.squaredDistanceTo(box.getPos());
        }
        box = clientPlayerEntity.getBoundingBox().stretch(vec3d2.multiply(d)).expand(1.0);
        return ProjectileUtil.raycast((Entity)clientPlayerEntity, (Vec3d)vec3d, (Vec3d)vec3d3, (Box)box, entity2 -> entity2 != clientPlayerEntity && entity2.canHit() && entity2.isAlive() && !entity2.isSpectator(), (double)d2);
    }

    public static boolean rayEnters(Vec3d vec3d, double d, Box box) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (clientPlayerEntity == null) {
            return false;
        }
        Vec3d vec3d2 = clientPlayerEntity.getEyePos();
        if (box.contains(vec3d2)) {
            return true;
        }
        Optional optional = box.raycast(vec3d2, vec3d2.add(vec3d.multiply(d)));
        return optional.isPresent();
    }

    public static boolean eating() {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (clientPlayerEntity == null || !clientPlayerEntity.isUsingItem()) {
            return false;
        }
        ItemStack itemStack = clientPlayerEntity.getActiveItem();
        if (itemStack.isEmpty()) {
            return false;
        }
        if (itemStack.contains(DataComponentTypes.field_50075)) {
            return true;
        }
        UseAction useAction = itemStack.getUseAction();
        return useAction == UseAction.field_8950 || useAction == UseAction.field_8946;
    }

    public static boolean inWeb() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || minecraftClient.world == null) {
            return false;
        }
        BlockPos blockPos = minecraftClient.player.getBlockPos();
        if (minecraftClient.world.getBlockState(blockPos).isOf(Blocks.field_10343) || minecraftClient.world.getBlockState(blockPos.up()).isOf(Blocks.field_10343) || minecraftClient.world.getBlockState(BlockPos.ofFloored((double)minecraftClient.player.getX(), (double)(minecraftClient.player.getY() + 0.5), (double)minecraftClient.player.getZ())).isOf(Blocks.field_10343) || minecraftClient.world.getBlockState(BlockPos.ofFloored((double)minecraftClient.player.getX(), (double)(minecraftClient.player.getY() + (double)1.2f), (double)minecraftClient.player.getZ())).isOf(Blocks.field_10343)) {
            return true;
        }
        Box box = minecraftClient.player.getBoundingBox();
        for (int i = blockPos.getX() - 2; i <= blockPos.getX() + 2; ++i) {
            for (int j = blockPos.getY() - 1; j <= blockPos.getY() + 4; ++j) {
                for (int k = blockPos.getZ() - 2; k <= blockPos.getZ() + 2; ++k) {
                    BlockPos blockPos2 = new BlockPos(i, j, k);
                    if (!box.intersects(new Box(blockPos2)) || !minecraftClient.world.getBlockState(blockPos2).isOf(Blocks.field_10343)) continue;
                    return true;
                }
            }
        }
        return false;
    }

    public static Vec3d closest(Entity entity2) {
        Vec3d vec3d = MinecraftClient.getInstance().player.getEyePos();
        Box box = entity2.getBoundingBox();
        return new Vec3d(MathHelper.clamp((double)vec3d.x, (double)box.minX, (double)box.maxX), MathHelper.clamp((double)vec3d.y, (double)box.minY, (double)box.maxY), MathHelper.clamp((double)vec3d.z, (double)box.minZ, (double)box.maxZ));
    }
}

