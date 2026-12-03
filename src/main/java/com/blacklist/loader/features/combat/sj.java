/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.math.Vec3d;

public final class sj {
    private sj() {
    }

    public static List<BlockPos> K(List<BlockPos> list, String string) {
        LinkedHashSet<BlockPos> linkedHashSet = new LinkedHashSet<BlockPos>();
        if (!string.equals("Head")) {
            for (BlockPos blockPos : list) {
                linkedHashSet.add(blockPos.method_10074());
            }
        }
        for (BlockPos blockPos : list) {
            for (Direction direction : Direction.Type.field_11062) {
                BlockPos blockPos2 = blockPos.method_10093(direction);
                if (list.contains(blockPos2)) continue;
                linkedHashSet.add(blockPos2);
                if (string.equals("Legs")) continue;
                linkedHashSet.add(blockPos2.up());
            }
        }
        if (!string.equals("Legs")) {
            for (BlockPos blockPos : list) {
                linkedHashSet.add(blockPos.up(2));
            }
        }
        return List.copyOf(linkedHashSet);
    }

    public static List<BlockPos> M(List<BlockPos> list) {
        if (list.isEmpty()) {
            return List.of();
        }
        int n2 = list.stream().mapToInt(Vec3i::getY).max().orElse(0);
        LinkedHashSet<BlockPos> linkedHashSet = new LinkedHashSet<BlockPos>();
        for (BlockPos blockPos : list) {
            if (blockPos.getY() != n2) continue;
            for (Direction direction : Direction.Type.field_11062) {
                BlockPos blockPos2 = blockPos.method_10093(direction);
                if (list.contains(blockPos2) || !list.contains(blockPos2.method_10074())) continue;
                linkedHashSet.add(blockPos2);
            }
        }
        return List.copyOf(linkedHashSet);
    }

    public static List<BlockPos> roofSupports(List<BlockPos> list, Vec3d vec3d) {
        return sj.M(list).stream().sorted(Comparator.comparingDouble(blockPos -> Vec3d.ofCenter(blockPos).squaredDistanceTo(vec3d)).reversed()).toList();
    }

    public static Vec3d E(PlayerEntity playerEntity, double d2) {
        Vec3d vec3d = playerEntity.getVelocity();
        if (vec3d.horizontalLengthSquared() < 1.0E-8) {
            vec3d = new Vec3d(playerEntity.getX() - playerEntity.lastX, playerEntity.getY() - playerEntity.lastY, playerEntity.getZ() - playerEntity.lastZ);
        }
        return playerEntity.getEntityPos().add(vec3d.multiply(d2));
    }

    public static List<BlockPos> I(PlayerEntity playerEntity, Vec3d vec3d) {
        Box box = playerEntity.getBoundingBox().offset(vec3d.subtract(playerEntity.getEntityPos()));
        int n2 = (int)Math.floor(vec3d.y + 0.01);
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>(4);
        for (int i2 = (int)Math.floor(box.minX + 0.001); i2 <= (int)Math.floor(box.maxX - 0.001); ++i2) {
            for (int i3 = (int)Math.floor(box.minZ + 0.001); i3 <= (int)Math.floor(box.maxZ - 0.001); ++i3) {
                arrayList.add(new BlockPos(i2, n2, i3));
            }
        }
        return arrayList;
    }
}

