/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.spawner.RealItemProtection
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.ma;
import com.blacklist.spawner.RealItemProtection;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;

public final class a {
    private static Object A;
    private static final Map<BlockPos, Long> f;

    private static void m() {
        ClientWorld clientWorld = MinecraftClient.getInstance().world;
        if (clientWorld != A) {
            A = clientWorld;
            f.clear();
        }
        long l5 = System.currentTimeMillis();
        f.values().removeIf(l9 -> l9 < l5);
    }

    public static void H(BlockPos blockPos) {
        a.m();
        f.put(blockPos.toImmutable(), System.currentTimeMillis() + 10000L);
    }

    public static void tick() {
        a.m();
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.world == null || f.isEmpty()) {
            return;
        }
        for (Entity entity : minecraftClient.world.getEntities()) {
            if (!(entity instanceof ItemEntity)) continue;
            ItemEntity itemEntity = (ItemEntity)entity;
            a.M(itemEntity);
        }
    }

    public static void M(ItemEntity itemEntity) {
        a.m();
        if (itemEntity == null || ma.Q().s(itemEntity.getStack().getItem()) == null) {
            return;
        }
        for (BlockPos blockPos : f.keySet()) {
            if (!(itemEntity.squaredDistanceTo((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5) < 4.0)) continue;
            RealItemProtection.mark((ItemStack)itemEntity.getStack(), (boolean)true);
            return;
        }
    }

    static {
        f = new HashMap<BlockPos, Long>();
    }
}

