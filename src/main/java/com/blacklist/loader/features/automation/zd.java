/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.world.NativeMining
 *  com.blacklist.world.WorldAutomation
 *  com.blacklist.loader.CropHarvest
 *  com.blacklist.loader.CropHarvest$Host
 *  com.blacklist.module.Module
 */
package com.blacklist.loader.features.automation;

import com.blacklist.world.NativeMining;
import com.blacklist.world.WorldAutomation;
import com.blacklist.loader.CropHarvest;
import com.blacklist.module.Module;
import java.util.Iterator;
import net.minecraft.block.Block;
import net.minecraft.block.CropBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;

public final class zd
implements CropHarvest {
    private CropHarvest.Host y;

    private static boolean d(BlockPos blockPos) {
        CropBlock cropBlock;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!minecraftClient.world.isChunkLoaded(blockPos)) {
            return false;
        }
        BlockState blockState = minecraftClient.world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        return block instanceof CropBlock && (cropBlock = (CropBlock)block).isMature(blockState);
    }

    public void tick(CropHarvest.Host host) {
        this.y = host;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        double d2 = Math.min(host.range(), minecraftClient.player.getBlockInteractionRange());
        int n2 = (int)Math.ceil(d2);
        BlockPos blockPos = minecraftClient.player.getBlockPos();
        BlockPos blockPos2 = null;
        double d3 = d2 * d2;
        for (BlockPos blockPos3 : BlockPos.iterate(blockPos.method_10069(-n2, -n2, -n2), blockPos.method_10069(n2, n2, n2))) {
            double d4;
            if (!zd.d(blockPos3) || (d4 = minecraftClient.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(blockPos3))) >= d3 || host.legit() && NativeMining.visibleHit((BlockPos)blockPos3, (double)d2) == null) continue;
            blockPos2 = blockPos3.toImmutable();
            d3 = d4;
        }
        if (blockPos2 == null) {
            NativeMining.release((Module)host.module());
            host.status("No mature crops in reach");
            return;
        }
        Iterator<BlockPos> iterator = blockPos2;
        NativeMining.request((WorldAutomation)host.module(), iterator, (double)d2, (boolean)host.legit(), (float)35.0f, (boolean)false, () -> zd.d(iterator));
    }

    public void close() {
        if (this.y != null) {
            NativeMining.release((Module)this.y.module());
        }
    }
}

