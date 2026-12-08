/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.rig.RigTable
 *  com.blacklist.rig.log.CardEventLog
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.mp;
import com.blacklist.rig.RigTable;
import com.blacklist.rig.log.CardEventLog;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.entity.ItemEntity;
import net.minecraft.block.DispenserBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;

final class l_ {
    private static final Map<ItemEntity, Boolean> q = new WeakHashMap<ItemEntity, Boolean>();

    private l_() {
    }

    static void c(MinecraftClient minecraftClient, RigTable rigTable, String string, ItemEntity itemEntity, String string2, String string3, boolean bl) {
        if (minecraftClient == null || minecraftClient.world == null || itemEntity.age > 20 || itemEntity.isRemoved()) {
            return;
        }
        mp mp2 = mp.c();
        if (mp2.x()) {
            return;
        }
        BlockPos blockPos = mp2.j(rigTable);
        if (blockPos == null) {
            return;
        }
        BlockState blockState = minecraftClient.world.getBlockState(blockPos);
        if (!(blockState.getBlock() instanceof DispenserBlock)) {
            return;
        }
        Direction direction = blockState.get(DispenserBlock.FACING);
        Vec3d vec3d = Vec3d.ofCenter(blockPos).add((double)direction.getOffsetX() * 0.7, (double)direction.getOffsetY() * 0.7, (double)direction.getOffsetZ() * 0.7);
        if (itemEntity.squaredDistanceTo(vec3d) > 2.25 || q.put(itemEntity, true) != null) {
            return;
        }
        CardEventLog.game((String)string, (String)CardEventLog.outcome((String)string2, (String)string3, (boolean)bl, (boolean)true));
    }
}

