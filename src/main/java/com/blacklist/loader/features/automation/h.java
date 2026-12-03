/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.ToolSwitch
 *  com.blacklist.loader.ToolSwitch$Host
 */
package com.blacklist.loader.features.automation;

import com.blacklist.loader.ToolSwitch;
import com.blacklist.loader.features.automation.w;
import java.util.ArrayList;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.block.AbstractBlock;

public final class h
implements ToolSwitch {
    private final w.s G = new w.s();
    private Object c;
    private Object Q;
    private int K = -1;
    private ItemStack Z;
    private ToolSwitch.Host r;

    public void enable(ToolSwitch.Host host) {
        this.r = host;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        this.G.M(-1, false);
        this.K = -1;
        this.Z = null;
        this.c = minecraftClient.world;
        this.Q = minecraftClient.player;
    }

    public void tick(ToolSwitch.Host host) {
        this.r = host;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.c != minecraftClient.world || this.Q != minecraftClient.player) {
            this.G.M(-1, false);
            this.K = -1;
            this.Z = null;
            this.c = minecraftClient.world;
            this.Q = minecraftClient.player;
        }
        if (!host.mining()) {
            this.release(host);
        }
    }

    public void release(ToolSwitch.Host host) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.world == this.c && minecraftClient.player == this.Q && minecraftClient.player != null) {
            PlayerInventory playerInventory = minecraftClient.player.getInventory();
            playerInventory.setSelectedSlot(this.G.M(playerInventory.getSelectedSlot(), host.restore() && this.K >= 0 && playerInventory.getStack(this.K) == this.Z));
        } else {
            this.G.M(-1, false);
        }
        this.K = -1;
        this.Z = null;
    }

    public boolean beforeMine(ToolSwitch.Host host, BlockPos blockPos) {
        int n2;
        int n3;
        BlockHitResult blockHitResult;
        this.r = host;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.c != minecraftClient.world || this.Q != minecraftClient.player) {
            return false;
        }
        Object object = minecraftClient.crosshairTarget;
        if (!(object instanceof BlockHitResult && (blockHitResult = (BlockHitResult)object).getBlockPos().equals(blockPos) && minecraftClient.world.isChunkLoaded(blockPos))) {
            return false;
        }
        if (minecraftClient.player.isBlockBreakingRestricted(minecraftClient.world, blockPos, minecraftClient.interactionManager.getCurrentGameMode()) || !minecraftClient.world.getWorldBorder().contains(blockPos)) {
            return false;
        }
        object = minecraftClient.world.getBlockState(blockPos);
        if (((AbstractBlock.AbstractBlockState)object).isAir() || ((AbstractBlock.AbstractBlockState)object).getHardness(minecraftClient.world, blockPos) <= 0.0f) {
            return false;
        }
        PlayerInventory playerInventory = minecraftClient.player.getInventory();
        ArrayList<w.z> arrayList = new ArrayList<w.z>(9);
        for (n3 = 0; n3 < 9; ++n3) {
            arrayList.add(w.u(playerInventory.getStack(n3), (BlockState)object, host.protect()));
        }
        n3 = playerInventory.getSelectedSlot();
        if (this.K == n3 && playerInventory.getStack(n3) != this.Z) {
            this.G.q();
        }
        if ((n2 = this.G.c(n3, w.Q(arrayList, n3))) != n3) {
            playerInventory.setSelectedSlot(n2);
            this.K = n2;
            this.Z = playerInventory.getStack(n2);
        }
        return n2 != n3;
    }

    public void close() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.r != null && minecraftClient != null) {
            this.release(this.r);
        } else {
            this.G.M(-1, false);
            this.K = -1;
            this.Z = null;
        }
    }
}

