/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.PlacementControl
 *  com.blacklist.loader.TrapDenial
 *  com.blacklist.module.modules.combat.AutoCrystal
 */
package com.blacklist.loader.features.combat;

import com.blacklist.control.PlacementControl;
import com.blacklist.loader.TrapDenial;
import com.blacklist.loader.features.combat.sj;
import com.blacklist.module.modules.combat.AutoCrystal;
import java.util.Comparator;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.world.ClientWorld;

public final class m
implements TrapDenial {
    public static final TrapDenial J = new m();

    public List<BlockPos> feet(PlayerEntity playerEntity) {
        return sj.I(playerEntity, playerEntity.getEntityPos());
    }

    public List<BlockPos> trapCells(List<BlockPos> list) {
        int n2 = list.getFirst().getY();
        return sj.K(list, "Full").stream().filter(blockPos -> blockPos.getY() > n2).toList();
    }

    public List<BlockPos> bases(List<BlockPos> list) {
        int n2 = list.getFirst().getY();
        return sj.K(list, "Full").stream().filter(blockPos -> blockPos.getY() == n2).toList();
    }

    public List<BlockPos> covered(BlockPos blockPos2, List<BlockPos> list) {
        Box box = AutoCrystal.crystalBox((BlockPos)blockPos2);
        return list.stream().filter(blockPos -> box.intersects(new Box((BlockPos)blockPos))).toList();
    }

    public boolean crystalSpot(ClientWorld clientWorld, BlockPos blockPos) {
        if (!clientWorld.isChunkLoaded(blockPos) || !clientWorld.getWorldBorder().contains(blockPos)) {
            return false;
        }
        BlockState blockState = clientWorld.getBlockState(blockPos);
        return (blockState.isOf(Blocks.OBSIDIAN) || blockState.isOf(Blocks.BEDROCK)) && clientWorld.isAir(blockPos.up()) && clientWorld.getOtherEntities(null, new Box(blockPos.up()).stretch(0.0, 1.0, 0.0)).isEmpty();
    }

    public boolean open(ClientWorld clientWorld, BlockPos blockPos) {
        return PlacementControl.replaceable((BlockPos)blockPos) && clientWorld.canPlace(Blocks.OBSIDIAN.getDefaultState(), blockPos, ShapeContext.absent());
    }

    public List<BlockPos> candidates(ClientWorld clientWorld, List<BlockPos> list, List<BlockPos> list2, Vec3d vec3d) {
        return this.bases(list).stream().filter(blockPos -> this.crystalSpot(clientWorld, (BlockPos)blockPos)).filter(blockPos -> !this.covered((BlockPos)blockPos, list2).isEmpty()).sorted(Comparator.comparingInt((BlockPos blockPos) -> -this.covered((BlockPos)blockPos, list2).size()).thenComparingDouble(blockPos -> Vec3d.ofCenter(blockPos).squaredDistanceTo(vec3d))).toList();
    }
}

