/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.WebPlan
 *  com.blacklist.loader.WebPlan$Cells
 */
package com.blacklist.loader.features.combat;

import com.blacklist.loader.WebPlan;
import com.blacklist.loader.features.combat.sj;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.block.AbstractSignBlock;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public final class k
implements WebPlan {
    public static final WebPlan c = new k();

    public List<BlockPos> feet(PlayerEntity playerEntity, ClientWorld clientWorld, double d2) {
        double d3 = d2 != 0.0 && k.D(playerEntity, clientWorld) ? 0.0 : d2;
        return sj.I(playerEntity, sj.E(playerEntity, d3));
    }

    private static boolean D(PlayerEntity playerEntity, ClientWorld clientWorld) {
        for (BlockPos blockPos : sj.I(playerEntity, playerEntity.getEntityPos())) {
            if (!clientWorld.getBlockState(blockPos).isOf(Blocks.field_10343)) continue;
            return true;
        }
        return false;
    }

    public List<BlockPos> trapFeet(List<BlockPos> arrayList, List<BlockPos> list) {
        LinkedHashSet<BlockPos> linkedHashSet = new LinkedHashSet<BlockPos>();
        for (BlockPos blockPos : list) {
            if (blockPos.getY() != ((BlockPos)arrayList.getFirst()).getY() - 1) continue;
            linkedHashSet.add(blockPos.up());
        }
        return linkedHashSet.isEmpty() ? arrayList : new ArrayList(linkedHashSet);
    }

    public WebPlan.Cells cells(List<BlockPos> list, boolean bl, boolean bl2, boolean bl3, boolean bl4, boolean bl5) {
        LinkedHashSet<BlockPos> linkedHashSet = new LinkedHashSet<BlockPos>();
        LinkedHashSet<BlockPos> linkedHashSet2 = new LinkedHashSet<BlockPos>();
        for (BlockPos blockPos : list) {
            if (bl) {
                linkedHashSet.add(blockPos);
            }
            if (bl5) {
                linkedHashSet2.add(blockPos.up());
            } else if (bl2) {
                linkedHashSet.add(blockPos.up());
            }
            for (Direction direction : Direction$Type.field_11062) {
                BlockPos blockPos2 = blockPos.method_10093(direction);
                if (list.contains(blockPos2)) continue;
                if (bl3) {
                    linkedHashSet.add(blockPos2);
                }
                if (!bl4) continue;
                linkedHashSet.add(blockPos2.up());
            }
        }
        return new WebPlan.Cells(List.copyOf(linkedHashSet), List.copyOf(linkedHashSet2));
    }

    public Item sign(ClientPlayerEntity clientPlayerEntity) {
        for (int i2 = 0; i2 < 9; ++i2) {
            BlockItem blockItem;
            Item item = clientPlayerEntity.getInventory().getStack(i2).getItem();
            if (!(item instanceof BlockItem) || !((blockItem = (BlockItem)item).getBlock() instanceof AbstractSignBlock)) continue;
            return item;
        }
        return null;
    }
}

